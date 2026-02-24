/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.search;

import it.unical.mat.chesscake.core.gameplay.Play;
import it.unical.mat.chesscake.core.objects.Chessboard;
import it.unical.mat.chesscake.core.objects.ChessboardItem;
import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.Piece;
import it.unical.mat.chesscake.core.objects.PiecesColor;

/**
 * @author Agostino
 *
 */
public abstract class DeepSearch
{
	protected Chessboard< ChessboardItem > chessboard=null;
	protected PiecesColor agentColor=null;
	
	public DeepSearch( final Chessboard< ChessboardItem > chessboard,
							final PiecesColor agentColor )
	{
		this.chessboard=chessboard;
		this.agentColor=agentColor;
	}
	
	public abstract Object search();
	
	protected Play applyMove( final Move m, final PiecesColor turnColor )
	{
		return new Play(m, chessboard.apply(m), turnColor);
	}
	
	protected void undoMove( final Play play )
	{
		Move undoMove=play.getMove();
		undoMove.reverse();
		undoMove.apply(chessboard);
		undoMove.reverse();
		final Piece eatenPiece=play.getEatenPiece();
		if ( eatenPiece!=null )
			chessboard.setItem( undoMove.getTo(), eatenPiece );
	}
	
}
