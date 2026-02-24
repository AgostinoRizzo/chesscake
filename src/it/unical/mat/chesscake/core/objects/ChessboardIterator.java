/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

import java.util.Iterator;

/**
 * @author Agostino
 *
 */
public class ChessboardIterator extends Square implements Iterator< ChessboardItem >
{
	private Chessboard< ChessboardItem > chessboard=null;
	
	public ChessboardIterator( Chessboard< ChessboardItem > _chessboard, final int row, final int col )
	{
		super( row, col );
		this.chessboard=_chessboard;
	}

	@Override
	public boolean hasNext()
	{
		return ( row<chessboard.getSize() );
	}

	@Override
	public ChessboardItem next()
	{
		if ( !hasNext() )
			return null;
		
		ChessboardItem ans=chessboard.getItem( this );
		
		++col;
		if ( col>=chessboard.getSize() )
		{
			col=0;
			++row;
		}
		
		return ans;
	}

}
