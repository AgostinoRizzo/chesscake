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
public class OptimizedMatchDeepSearch extends MatchDeepSearch
{
	public static final boolean USE_SAFE_MOVES_DEEP_SEARCH = true;

	public OptimizedMatchDeepSearch( final Chessboard< ChessboardItem > chessboard,
									 final PiecesColor agentColor )
	{
		super(chessboard, agentColor);
	}
	public OptimizedMatchDeepSearch( Chessboard< ChessboardItem > chessboard, 
									 final PiecesColor agentColor,
									 final List< Move > bestRootMoves )
	{
		super(chessboard, agentColor, bestRootMoves);
	}

	@Override
	public Object search()
	{
		Solution sol=new Solution();
		sol.setValue(LevelWeightStack.MIN_STACK);
		lookAheadAlphaBeta( SEARCH_DEPTH, 0, LevelWeightStack.MIN_STACK, LevelWeightStack.MAX_STACK, this.agentColor, sol, bestRootMoves );
		return sol.getMove();
	}
	
	@SuppressWarnings("unchecked")
	protected LevelWeightStack lookAheadAlphaBeta( int depth, int plyDepth, LevelWeightStack a, LevelWeightStack b, PiecesColor turnColor, Solution sol, List< Move > bestMoves )
	{
		if ( depth<=0 || chessboard.getEvaluator(turnColor).finalState() )
			return LevelWeightStack.MIN_STACK;
	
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
		Play play=null;
		LevelWeightStack ans;
		LevelWeightStack value= ( turnColor==this.agentColor ) 
								? LevelWeightStack.MIN_STACK
								: LevelWeightStack.MAX_STACK;
		
		BestGreedyMovesProvider evaluationProvider= (depth==1) ? new BestGreedyMovesProvider(turnColor) : null;
		
		for( Move m : allLegalMoves )
		{		
			play=applyMove( m, turnColor );

			if ( depth>1 )
			{
				ans = lookAheadAlphaBeta( depth-1, plyDepth+1, a.cloneStack(), b.cloneStack(), PiecesColor.getOppositeColor(turnColor), null, null );
				
				if ( turnColor==this.agentColor ) // maximizing ...
				{
					value=LevelWeightStack.max(	value, ans ).cloneStack();
					a=LevelWeightStack.max( a, value ).cloneStack();
				}
				else                         // minimizing ...
				{
					value=LevelWeightStack.min(	value, ans ).cloneStack();
					b=LevelWeightStack.min( b, value ).cloneStack();
				}
		
				updateSolution(sol, m, ans);
				undoMove( play );
				
				if ( a.gratherEqual(b) )   // cut-off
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
			return evaluationProvider.getBestGreedyMoveValue();
		}
	
		return value;
	}
}
