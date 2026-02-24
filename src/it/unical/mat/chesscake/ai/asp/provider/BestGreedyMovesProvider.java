/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.provider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import it.unical.mat.chesscake.ai.asp.lang.ASPChooseMoveFact;
import it.unical.mat.chesscake.ai.asp.lang.ASPResources;
import it.unical.mat.chesscake.ai.asp.lang.LevelWeightStack;
import it.unical.mat.chesscake.ai.asp.lang.TacticFact;
import it.unical.mat.chesscake.core.gameplay.Match;
import it.unical.mat.chesscake.core.objects.ChessboardConfiguration;
import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.PiecesColor;
import it.unical.mat.embasp.base.InputProgram;
import it.unical.mat.embasp.base.OptionDescriptor;
import it.unical.mat.embasp.base.Output;
import it.unical.mat.embasp.languages.asp.AnswerSet;
import it.unical.mat.embasp.languages.asp.AnswerSets;

/**
 * @author Agostino
 *
 */
public class BestGreedyMovesProvider extends AbstractASPProvider
{
	protected final String OPTION = "-silent -filter=choose -filter=forkDescription -filter=overloadDescription";
	protected static InputProgram inputProgram=null;
	
	protected List< ChessboardConfiguration > chessboardConfigurations=new ArrayList<>();
	protected List< Move > movesToChessboardConfigs=new ArrayList<>();
	protected PiecesColor agentColor=null;
	protected List< Move > bestGreedyMoves=new ArrayList<>();
	protected Map< Move, LevelWeightStack > bestGreedyMovesValues=null;
	
	protected List< TacticFact > tactics=new ArrayList<>();
	
	static
	{
		inputProgram=new InputProgram( getEncodings( ASPResources.ASP_GREEDY_MOVES_ENCODING_PATH )+
									   getEncodings( ASPResources.ASP_MOVEMENTS_ENCODING_PATH )+
									   getEncodings( ASPResources.ASP_TACTIC_ANALYSIS_ENCODING_PATH ));
	}
	
	public BestGreedyMovesProvider( final PiecesColor agentColor )
	{
		this.agentColor=agentColor;
	}
	

	public void addChessboardConfiguration( final ChessboardConfiguration chessboardConfiguration, final Move moveToConfig )
	{
		chessboardConfigurations.add( chessboardConfiguration );
		movesToChessboardConfigs.add( moveToConfig );
	}
	
	@Override
	public void solve()
	{		
		if ( chessboardConfigurations.isEmpty() )
			return;
			
		handler.removeAll();
		handler.addProgram( inputProgram );
		
		final int N_CONFIGS=chessboardConfigurations.size();
		for ( int configId=0; configId<N_CONFIGS; ++configId )
		{
			handler.addProgram( new InputProgram( 
					GreedyEvaluationASPProvider.getChessboardConfigurationFacts( chessboardConfigurations.get(configId), configId) ) );
			handler.addProgram( new InputProgram( 
					GreedyEvaluationASPProvider.getMoveConfigurationFacts( movesToChessboardConfigs.get(configId), configId) ) );
			handler.addProgram( new InputProgram( 
					GreedyEvaluationASPProvider.getPiecesPlacementBonusesFacts( chessboardConfigurations.get(configId), configId) ) );
		}
		
		handler.addProgram( new InputProgram( GreedyEvaluationASPProvider.getAgentColorFact(agentColor) ) );
		handler.addProgram( new InputProgram( GreedyEvaluationASPProvider.getAiPersonalityPrioritiesFacts() ) );
		
		handler.addOption( new OptionDescriptor( getHandlerOptions() ) );
		
		final Output out=handler.startSync();
		
		if ( !(out instanceof AnswerSets) )
			return;
		
		final List<AnswerSet> answerSets=( (AnswerSets) out).getAnswersets();
		if ( answerSets.isEmpty() )
			return;
		
		final int N_ANS=answerSets.size();
		Set<Object> atoms;
		
		bestGreedyMoves.clear();
		
		bestGreedyMovesValues=EvaluationASPProvider.parseChooseMoveLevelWeightStacks(out.getOutput(), "choose");
		
		for( int iAns=0; iAns<N_ANS; ++iAns )
			try
			{
				atoms = answerSets.get(iAns).getAtoms();
				tactics.clear();
				
				if ( !atoms.isEmpty() )
				{
					for( final Object obj : atoms )
						if ( obj instanceof ASPChooseMoveFact )
							bestGreedyMoves.add( ((ASPChooseMoveFact) obj).getMove() );
						else if ( obj instanceof TacticFact )
							addTacticDescription( (TacticFact) obj );
				}
			} 
			catch ( Exception e)
			{
				e.printStackTrace();
			}
		
		for ( TacticFact tactic : tactics )
			reasoningStatements.add( tactic );
		
		Match.getInstance().getReasoningStatements().addAll( getReasoningStatements() );
	}
	
	public List< Move > getBestGreedyMoves()
	{
		return bestGreedyMoves;
	}
	
	public List< ChessboardConfiguration > getBestGreedyConfigs()
	{
		List< ChessboardConfiguration > ans=new ArrayList<>();
		for ( Move move : bestGreedyMoves )
			for ( ChessboardConfiguration config : chessboardConfigurations )
				if ( config.getOriginatorMove().equals(move) )
				{
					ans.add(config);
					break;
				}
		return ans;
	}
	
	public LevelWeightStack getBestGreedyMoveValue()
	{
		if ( bestGreedyMovesValues.isEmpty() )
			return null;
		return bestGreedyMovesValues.get( bestGreedyMovesValues.keySet().iterator().next() );
	}
	
	public List< TacticFact > getTacticsDescriptions()
	{
		return tactics;
	}
	
	protected String getHandlerOptions()
	{
		return OPTION;
	}
	
	protected void addTacticDescription( final TacticFact tactic )
	{
		if ( !tactics.contains( tactic ) )
			tactics.add( tactic );
	}
}
