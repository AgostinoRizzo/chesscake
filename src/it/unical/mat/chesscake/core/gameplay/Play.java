/**
 * 
 */
package it.unical.mat.chesscake.core.gameplay;

import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.Piece;
import it.unical.mat.chesscake.core.objects.PiecesColor;

/**
 * @author Agostino
 *
 */
public class Play
{
	private Move move=null;
	private Piece eatenPiece=null;
	private PiecesColor turn=null;
	
	public Play( Move move, Piece eatenPiece, PiecesColor turn )
	{
		this.move=move;
		this.eatenPiece=eatenPiece;
		this.turn=turn;
	}
	
	public Move getMove()
	{
		return move;
	}
	
	public Piece getEatenPiece()
	{
		return eatenPiece;
	}
	
	public void setEatenPiece( Piece eatenPiece )
	{
		this.eatenPiece = eatenPiece;
	}
	
	public PiecesColor getTurn()
	{
		return turn;
	}
	
	@Override
	public String toString()
	{
		return turn.toString()+" - "+move.toString();
	}
}
