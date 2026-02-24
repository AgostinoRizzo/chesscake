/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

import java.util.List;

/**
 * @author Agostino
 *
 */
public interface Chessboard<T> extends Iterable< ChessboardItem >
{
	public int  getSize();
	public T    getItem( final Square from );
	public void setItem( final Square to, T item );
	
	public void clear();
	public void setup() ;
	
	public List< Move > allLegalMoves( final PiecesColor color );
	public Piece        apply( final Move m );
	
	public ChessboardEvaluator getEvaluator( final PiecesColor color );
	//public ChessboardIterator iterator();
	
	public char[][] getHashEncoding();
}
