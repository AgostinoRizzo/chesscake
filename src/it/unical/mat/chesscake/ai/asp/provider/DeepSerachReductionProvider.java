/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.provider;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import it.unical.mat.chesscake.ai.asp.lang.ASPReduceMoveFact;
import it.unical.mat.chesscake.ai.asp.lang.ASPResources;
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
public class DeepSerachReductionProvider extends AbstractASPProvider
{
	protected final String OPTION = "-silent -filter=reduce";
	protected static InputProgram inputProgram=null;
	
	protected List< ChessboardConfiguration > chessboardConfigurations=new ArrayList<>();
	protected ChessboardConfiguration currentChessboardConfiguration=null;
	protected PiecesColor currentAgentColor=null;
	
	protected List< Move > movesToReduce=new ArrayList<>();
	
	static
	{
		inputProgram=new InputProgram( getEncodings( ASPResources.ASP_DEEP_SERCH_REDUCTION_ENCODING_PATH )+
										getEncodings( ASPResources.ASP_TACTIC_THREATENING_ENCODING_PATH )+
										getEncodings( ASPResources.ASP_PIECES_MOVEMENTS_ENCODING_PATH ) );
	}
	
	public DeepSerachReductionProvider( final ChessboardConfiguration currentChessboardConfiguration, final PiecesColor currentAgentColor )
	{
		this.currentChessboardConfiguration=currentChessboardConfiguration;
		this.currentAgentColor=currentAgentColor;
	}
	

	public void addChessboardConfiguration( final ChessboardConfiguration chessboardConfiguration )
	{
		chessboardConfigurations.add( chessboardConfiguration );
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
			final ChessboardConfiguration config=chessboardConfigurations.get(configId);
			
			handler.addProgram( new InputProgram( 
					GreedyEvaluationASPProvider.getChessboardConfigurationFacts( config, configId, "nextPiece") ) );
			handler.addProgram( new InputProgram( 
					GreedyEvaluationASPProvider.getMoveConfigurationFacts( config.getOriginatorMove(), configId) ) );
			handler.addProgram( new InputProgram( 
					GreedyEvaluationASPProvider.getCapturedPieceFacts( config.getCapturedPiece(), configId) ) );
			/*handler.addProgram( new InputProgram( 
					GreedyEvaluationASPProvider.getAllMovesConfigurationFacts
						( config.getChessboard().allLegalMoves(PiecesColor.getOppositeColor(currentAgentColor)), configId, "nextLegalMoveOfBoard") ) );*/
		}
		
		if ( currentChessboardConfiguration.getChessboard().getEvaluator(currentAgentColor).kingInCheck() )
			handler.addProgram( new InputProgram( "inCheck.\n" ) );
		handler.addProgram( new InputProgram( GreedyEvaluationASPProvider.getAgentColorFact(PiecesColor.getOppositeColor(currentAgentColor), "nextAgentColor") ) );
		
		handler.addOption( new OptionDescriptor( getHandlerOptions() ) );
		
		final Output out=handler.startSync();
		
		/*System.out.println("ANSWER SETS: ");
		System.out.println(out.getOutput());
		
		System.out.println("INPUT PROGRAM: ");
		for ( int configId=0; configId<N_CONFIGS*2+2; ++configId )
		System.out.println(handler.getInputProgram(configId).getPrograms());*/
		
		if ( !(out instanceof AnswerSets) )
			return;
		
		final List<AnswerSet> answerSets=( (AnswerSets) out).getAnswersets();
		if ( answerSets.isEmpty() )
			return;
		
		final int N_ANS=answerSets.size();
		Set<Object> atoms;
		
		movesToReduce.clear();
		
		for( int iAns=0; iAns<N_ANS; ++iAns )
			try
			{
				atoms = answerSets.get(iAns).getAtoms();
				if ( !atoms.isEmpty() )
				{
					for( final Object obj : atoms )
						if ( obj instanceof ASPReduceMoveFact )
							movesToReduce.add( ((ASPReduceMoveFact) obj).getMove() );
				}
			} 
			catch ( Exception e)
			{
				e.printStackTrace();
			}
	}
	
	public List< Move > getMovesToReduce()
	{
		return movesToReduce;
	}
	
	protected String getHandlerOptions()
	{
		return OPTION;
	}
}
