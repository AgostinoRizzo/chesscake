/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public class Knight extends Piece 
{
	public Knight( final PiecesColor color, Chessboard< ChessboardItem > chessboard ) 
	{ super(color, chessboard);	}
	
	public Knight( final PiecesColor color, final Square location, Chessboard< ChessboardItem > chessboard ) 
	{ super(color, location, chessboard); }
	
	@Override
	public PieceType getType() 
	{ return PieceType.KNIGHT; }
	
	@Override
	public int getScore() 
	{ return 3; }

	@Override
	public Move legalMove(Square target)
	{
		if ( !canSit(target) )
			return null;
		
		if  ( (Math.abs( location.row-target.row )==2 && Math.abs( location.col-target.col )==1) ||
			  (Math.abs( location.row-target.row )==1 && Math.abs( location.col-target.col )==2) )
		{
			Move legalMove=new Move(location, target);
			return (!kingInCheckAfterMove(legalMove)) ? legalMove : null;
		}
		return null;
	}
	
	@Override
	public char getHashEncoding()
	{
		return ( color==PiecesColor.WHITE ) ? 'n' : 'N';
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
				{-50,-40,-30,-30,-30,-30,-40,-50 },
				{-40,-20,  0,  0,  0,  0,-20,-40 },
				{-30,  0, 10, 15, 15, 10,  0,-30 },
				{-30,  5, 15, 20, 20, 15,  5,-30 },
				{-30,  0, 15, 20, 20, 15,  0,-30 },
				{-30,  5, 10, 15, 15, 10,  5,-30 },
				{-40,-20,  0,  5,  5,  0,-20,-40 },
				{-50,-40,-30,-30,-30,-30,-40,-50 }
		};
}
