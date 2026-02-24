/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.provider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import it.unical.mat.chesscake.ai.asp.lang.BestChessboardConfigFact;
import it.unical.mat.chesscake.ai.asp.lang.LevelWeightStack;
import it.unical.mat.chesscake.ai.asp.lang.TacticFact;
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
public class GreedyEvaluationASPProvider extends EvaluationASPProvider
{
	public static final float BRANCHING_FILTER_FACTOR=1.0f;//0.3f 0.1f
	
	protected final String OPTION = "-silent -filter=isBestChessboardConf -filter=forkDescription -filter=overloadDescription"; //isBestChessboardConf -costbound=_
	
	
	private Map< Integer, LevelWeightStack > levelWeightStacks=new HashMap<>();
	private List< TacticFact > tactics=new ArrayList<>();
	
	public GreedyEvaluationASPProvider( PiecesColor agentColor, int playCount )
	{
		super(agentColor, playCount);
	}
	
	@Override
	public void solve()
	{		
		if ( chessboardConfigurations.isEmpty() )
			return;
			
		handler.removeAll();
		handler.addProgram( inputProgram );
		
		for ( Integer k : chessboardConfigurations.keySet() )
		{
			handler.addProgram( new InputProgram( 
					getChessboardConfigurationFacts( chessboardConfigurations.get(k), k) ) );
			handler.addProgram( new InputProgram( 
					getPiecesPlacementBonusesFacts( chessboardConfigurations.get(k), k) ) );
		}
		
		handler.addProgram( new InputProgram( getAgentColorFact(agentColor) ) );
		handler.addProgram( new InputProgram( getPlayCountFact(playCount) ) );
		
		for( int p=0; p<(chessboardConfigurations.size()*2+3); ++p )
			System.out.println(handler.getInputProgram(p).getPrograms());
		
		handler.addOption( new OptionDescriptor( getHandlerOptions() ) );
		
		final Output out=handler.startSync();
		if ( !(out instanceof AnswerSets) )
			return;
		
		final List<AnswerSet> answerSets=( (AnswerSets) out).getAnswersets();
		if ( answerSets.isEmpty() )
			return;
		
		levelWeightStacks.clear();
		Set<Object> atoms;
		
		Map< Integer, LevelWeightStack > lw=parseLevelWeightStacks(out.getOutput());
		tactics.clear();
		System.out.println( out.getOutput() );
		try
		{
			AnswerSet as;
			
			for ( Iterator< AnswerSet > it = answerSets.iterator(); it.hasNext();)
			{
				as=it.next();
				atoms = as.getAtoms();
			
				if ( !atoms.isEmpty() )
				{
					List< BestChessboardConfigFact > bestConfigs=new ArrayList<>();
					tactics.clear();
					
					for( final Object obj : atoms )
						if ( obj instanceof BestChessboardConfigFact )
							bestConfigs.add( (BestChessboardConfigFact) obj );
						else if ( obj instanceof TacticFact )
							addTacticDescription( (TacticFact) obj );
					
					if ( !bestConfigs.isEmpty() )
					{
						BestChessboardConfigFact bestChessboardConfig=bestConfigs.get(0);
						final int confId=bestChessboardConfig.getConfigId();
						levelWeightStacks.put( confId, lw.get(confId)/*.simplify()*/ );
						
						break;
						//System.out.println(bestConfigurationValue);
						//System.out.println( lw );
					}
				}
			}
		} 
		catch ( Exception e)
		{
			e.printStackTrace();
		}
		
		for ( TacticFact tactic : tactics )
			reasoningStatements.add( tactic );
	}
	
	public List< Move > getBestGreedyMoves()
	{
		List< Move > bestGreedyMoves=new ArrayList<>();
		final int N=levelWeightStacks.size();
		
		while( !levelWeightStacks.isEmpty() && bestGreedyMoves.size()<(N*BRANCHING_FILTER_FACTOR) )
		{
			int maxkey=-1;
			LevelWeightStack maxValue=LevelWeightStack.MIN_STACK;
			LevelWeightStack currValue;
			int k;
			
			for ( Iterator< Integer > it = levelWeightStacks.keySet().iterator(); it.hasNext(); )
			{
				k=it.next();
				currValue=levelWeightStacks.get(k);
				if ( maxkey<0 || currValue.grather( maxValue ) )
				{
					maxkey=k;
					maxValue=currValue;
				}	
			}
			
			bestGreedyMoves.add( chessboardConfigurations.get(maxkey).getOriginatorMove() );
			levelWeightStacks.remove( maxkey );
			System.out.println( "BEST k: "+maxkey);
			System.out.println(maxValue);
		}
		
		return bestGreedyMoves;
	}
	
	public List< TacticFact > getTacticsDescriptions()
	{
		return tactics;
	}
	
	@Override
	protected String getHandlerOptions()
	{
		return OPTION;
	}
	
	private void addTacticDescription( final TacticFact tactic )
	{
		if ( !tactics.contains( tactic ) )
			tactics.add( tactic );
	}
	
}
