/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.search;

import java.util.List;

import it.unical.mat.chesscake.ai.asp.lang.EvaluationValue;
import it.unical.mat.chesscake.ai.asp.lang.LookAheadSolution;
import it.unical.mat.chesscake.ai.asp.lang.ShannonStaticChessboardEvaluator;
import it.unical.mat.chesscake.ai.asp.lang.StaticChessboardEvaluator;
import it.unical.mat.chesscake.core.gameplay.Play;
import it.unical.mat.chesscake.core.objects.Chessboard;
import it.unical.mat.chesscake.core.objects.ChessboardItem;
import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.PiecesColor;

/**
 * @author Agostino
 *
 */
public class SafeMovesDeepSearch extends DeepSearch
{
	public static final int SEARCH_DEPTH = 3;
	private int searchDepth=SEARCH_DEPTH;
	
	public SafeMovesDeepSearch( final Chessboard< ChessboardItem > chessboard, final PiecesColor agentColor )
	{
		super(chessboard, agentColor);
	}
	
	public SafeMovesDeepSearch( final Chessboard< ChessboardItem > chessboard, final PiecesColor agentColor, final int searchDepth )
	{
		super(chessboard, agentColor);
		this.searchDepth=searchDepth;
	}

	@Override
	public Object search()
	{
		/* look ahead for "safe" moves. */
		LookAheadSolution safeMovesSol=new LookAheadSolution();
		safeMovesSol.getValue().toMin();
		lookAheadForSafeMoves( searchDepth, 0, EvaluationValue.MIN, EvaluationValue.MAX, this.agentColor, safeMovesSol );
		return safeMovesSol.getMoves();
	}
	
	protected EvaluationValue lookAheadForSafeMoves( int depth, int plyDepth, EvaluationValue a, EvaluationValue b, PiecesColor turnColor, LookAheadSolution sol )
	{
		if ( depth<=0 || chessboard.getEvaluator(turnColor).finalState() )
			return evaluateStaticConfiguration( chessboard, this.agentColor );
	
		List< Move > allLegalMoves=chessboard.allLegalMoves( turnColor );
		Play play=null;
		EvaluationValue ans;
		EvaluationValue value= ( turnColor==this.agentColor ) 
								? EvaluationValue.MIN
								: EvaluationValue.MAX;
		
		int newDepth;
		
		for( Move m : allLegalMoves )
		{		
			play=applyMove( m, turnColor );

			newDepth= depth-1;
			ans = lookAheadForSafeMoves( newDepth, plyDepth+1, a.clone(), b.clone(),	PiecesColor.getOppositeColor(turnColor), null );
	
			if ( turnColor==this.agentColor ) // maximizing ...
			{
				value=EvaluationValue.max(	value, ans ).clone();
				a=EvaluationValue.max( a, value ).clone();
			}
			else                         // minimizing ...
			{
				value=EvaluationValue.min(	value, ans ).clone();
				b=EvaluationValue.min( b, value ).clone();
			}
	
			updateLookAheadSolution(sol, m, ans);
	
			undoMove( play );
			
			if ( EvaluationValue.greaterEqual(a,b) )   // cut-off
				break;
		}
	
		return value;
	}
	
	private EvaluationValue evaluateStaticConfiguration( final Chessboard< ChessboardItem > conf, final PiecesColor color )
	{
		StaticChessboardEvaluator evaluator=new ShannonStaticChessboardEvaluator(conf, color);
		return evaluator.evaluate();
	}
	
	/*
	private List< Move > deepSearchReduction( final List< Move > allLegalMoves, final PiecesColor turnColor )
	{
		ChessboardConfiguration currentChessboardConfig=new ChessboardConfiguration(chessboard, null);
		DeepSerachReductionProvider reductionProvider=new DeepSerachReductionProvider(currentChessboardConfig, turnColor);
		Play play=null;
		
		for( Move m : allLegalMoves )
		{			
			play=applyMove( m, turnColor );
			reductionProvider.addChessboardConfiguration( new ChessboardConfiguration(chessboard, m) );
			undoMove( play );
		}
		
		reductionProvider.solve();
		return reductionProvider.getMovesToReduce();
	}
	*/
	
	private void updateLookAheadSolution( final LookAheadSolution sol, final Move currMove, final EvaluationValue currValue )
	{
		if ( sol!=null )
		{
			if ( EvaluationValue.greater( currValue, sol.getValue() ) )
			{
				sol.setValue(currValue.clone());
				sol.getMoves().clear();
				sol.getMoves().add( new Move(currMove) );
			}
			else if ( EvaluationValue.equals( currValue, sol.getValue() ) )
			{
				sol.setValue(currValue.clone());
				sol.getMoves().add( new Move(currMove) );
			}
		}
	}
}
