/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.search;

import java.util.List;

import it.unical.mat.chesscake.ai.asp.lang.LevelWeightStack;
import it.unical.mat.chesscake.ai.asp.lang.Solution;
import it.unical.mat.chesscake.ai.asp.provider.BestGreedyMovesProvider;
import it.unical.mat.chesscake.core.gameplay.Play;
import it.unical.mat.chesscake.core.objects.Chessboard;
import it.unical.mat.chesscake.core.objects.ChessboardConfiguration;
import it.unical.mat.chesscake.core.objects.ChessboardItem;
import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.PiecesColor;

/**
 * @author Agostino
 *
 */
public class MatchDeepSearch extends DeepSearch
{
	public static final int SEARCH_DEPTH = 2;
	
	protected List< Move > bestRootMoves=null;
	
	public MatchDeepSearch( final Chessboard< ChessboardItem > chessboard,
							final PiecesColor agentColor )
	{
		super(chessboard, agentColor);
	}
	public MatchDeepSearch( Chessboard< ChessboardItem > chessboard, 
							final PiecesColor agentColor,
							final List< Move > bestRootMoves )
	{
		super(chessboard, agentColor);
		this.bestRootMoves=bestRootMoves;
	}
	

	@Override
	public Object search()
	{
		return lookAheadAlphaBeta( SearchConfigs.MATCH_SEARCH_DEPTH, 0, this.agentColor, bestRootMoves ).getOriginatorMove();
	}
	
	@SuppressWarnings("unchecked")
	protected ChessboardConfiguration lookAheadAlphaBeta( int                depth, 
														  int                plyDepth,
														  PiecesColor        turnColor,
														  List< Move >       bestMoves )
	{
		if ( depth<=0 || chessboard.getEvaluator(turnColor).finalState() )
			return null;

		List< Move > allLegalMoves= ( bestMoves==null ) 
									? null
									: bestMoves;
		if (bestMoves==null )
		{
			if ( SearchConfigs.SAFE_MOVES_PRUNING )
			{
				SafeMovesDeepSearch safeMovesDeepSearch=new SafeMovesDeepSearch(chessboard, turnColor, SafeMovesDeepSearch.SEARCH_DEPTH-plyDepth);
				allLegalMoves=(List<Move>) safeMovesDeepSearch.search();
			}
			else
				allLegalMoves=chessboard.allLegalMoves(turnColor);
		}
		
		if ( SearchConfigs.GREEDY_MOVES_PRUNING && plyDepth==0 )
			allLegalMoves=greedyMovesPruning(allLegalMoves, turnColor);
		
		Play play=null;
		ChessboardConfiguration ans;

		if ( allLegalMoves.size()==1 )
		{
			final Move m=allLegalMoves.get(0);
			play=applyMove( m, turnColor );
			final ChessboardConfiguration config=new ChessboardConfiguration(chessboard, m);
			undoMove( play );
			return config;
		}

		BestGreedyMovesProvider evaluationProvider=new BestGreedyMovesProvider(turnColor);

		for( Move m : allLegalMoves )
		{			
			play=applyMove( m, turnColor );

			if ( depth>1 )
			{
				ans = lookAheadAlphaBeta( depth-1, plyDepth+1, PiecesColor.getOppositeColor(turnColor), null );
				ans.setOriginatorMove(m);
			}
			else
				ans=new ChessboardConfiguration(chessboard, m);
			evaluationProvider.addChessboardConfiguration( ans, m );
			
			undoMove( play );
		}
		
		evaluationProvider.solve();
		return evaluationProvider.getBestGreedyConfigs().get(0);
	}
	
	protected void updateSolution( final Solution sol, final Move currMove, final LevelWeightStack currValue )
	{
		if ( sol==null )
			return;
		if ( currValue.grather(sol.getValue()) )
		{
			sol.setMove(currMove);
			sol.setValue(currValue);
		}
	}
	
	protected List< Move > greedyMovesPruning( final List< Move > allLegalMoves, final PiecesColor turnColor )
	{
		BestGreedyMovesProvider evaluationProvider=new BestGreedyMovesProvider(agentColor);
		Play play;
		
		for( Move m : allLegalMoves )
		{			
			play=applyMove( m, turnColor );
			evaluationProvider.addChessboardConfiguration( new ChessboardConfiguration(chessboard, m), m);
			undoMove( play );
		}
		
		evaluationProvider.solve();
		return evaluationProvider.getBestGreedyMoves();
	}
	
/*	protected LevelWeightStack lookAheadAlphaBeta( int                depth, 
			   LevelWeightStack   a, 
			   LevelWeightStack   b, 
			   PiecesColor        turnColor, 
			   Solution           sol, 
			   List< Move >       bestMoves )
{
if ( depth<=0 || chessboard.getEvaluator(turnColor).finalState() )
return null;

List< Move > allLegalMoves= (bestMoves==null) 
? chessboard.allLegalMoves( turnColor ) 
: bestMoves;
Play play=null;
LevelWeightStack ans;
LevelWeightStack value= ( turnColor==this.agentColor ) 
? LevelWeightStack.MIN_STACK 
: LevelWeightStack.MAX_STACK;


BestGreedyMovesProvider evaluationProvider=new BestGreedyMovesProvider(agentColor)l;

for( Move m : allLegalMoves )
{			
play=applyMove( m, turnColor );

if ( evaluationProvider==null )
{
ans = lookAheadAlphaBeta( depth-1, a.cloneStack(), b.cloneStack(), 
	  PiecesColor.getOppositeColor(turnColor), 
	  null, null );

if ( turnColor==this.agentColor ) // maximizing ...
{
value=LevelWeightStack.max(	value, ans );
a=LevelWeightStack.max( a, value );
}
else                         // minimizing ...
{
value=LevelWeightStack.min(	value, ans );
b=LevelWeightStack.min( b, value );
}

updateSolution(sol, m, value);
undoMove( play );
if ( a.gratherEqual( b ) )   // cut-off
break;
}
else
{
evaluationProvider.addChessboardConfiguration( new ChessboardConfiguration(chessboard, m), m );
undoMove( play );
}
}

if ( evaluationProvider!=null )
{
evaluationProvider.solve();
evaluationProvider.getBestGreedyMoves();
evaluationProvider.get
}

return value;
}
*/
}
