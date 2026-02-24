/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public class King extends Piece 
{
	public King( final PiecesColor color, Chessboard< ChessboardItem > chessboard ) 
	{ super(color, chessboard);	}
	
	public King( final PiecesColor color, final Square location, Chessboard< ChessboardItem > chessboard ) 
	{ super(color, location, chessboard); }
	
	@Override
	public PieceType getType() 
	{ return PieceType.KING; }
	
	@Override
	public int getScore() 
	{ return Integer.MAX_VALUE; }

	@Override
	public Move legalMove(Square target)
	{
		if ( !canSit(target) )
			return null;
		
		if ( adjacentSquares( location, target ) )
		{
			Move legalMove=new Move(location, target);
			return (!kingInCheckAfterMove(legalMove)) ? legalMove : null;
		}
		return null;
	}

	@Override
	public char getHashEncoding()
	{
		return ( color==PiecesColor.WHITE ) ? 'k' : 'K';
	}
	
	@Override
	public int getPlacementBonus()
	{
		return getPlacementBonus( location, color ); 
	}
	
	public static int getPlacementBonus( final Square location, final PiecesColor color )
	{
		return ( color==PiecesColor.WHITE ) 
				? PLACEMENT_TABLE_BONUSES[ location.getRow() ][ location.getCol() ]/5 
				: PLACEMENT_TABLE_BONUSES[ 7-location.getRow() ][ 7-location.getCol() ]/5;
	}
	
	protected static final int[][] PLACEMENT_TABLE_BONUSES=
		{ 
				{-30,-40,-40,-50,-50,-40,-40,-30 },
				{-30,-40,-40,-50,-50,-40,-40,-30 },
				{-30,-40,-40,-50,-50,-40,-40,-30 },
				{-30,-40,-40,-50,-50,-40,-40,-30 },
				{-20,-30,-30,-40,-40,-30,-30,-20 },
				{-10,-20,-20,-20,-20,-20,-20,-10 },
				{ 20, 20,  0,  0,  0,  0, 20, 20 },
				{ 20, 30, 10,  0,  0, 10, 30, 20 }
		};
}
