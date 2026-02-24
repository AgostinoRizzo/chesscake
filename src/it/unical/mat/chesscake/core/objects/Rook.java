/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public class Rook extends Piece
{
	public Rook( final PiecesColor color, Chessboard< ChessboardItem > chessboard ) 
	{ super(color, chessboard);	}
	
	public Rook( final PiecesColor color, final Square location, Chessboard< ChessboardItem > chessboard ) 
	{ super(color, location, chessboard); }
	
	@Override
	public PieceType getType() 
	{ return PieceType.ROOK; }
	
	@Override
	public int getScore() 
	{ return 5; }

	@Override
	public Move legalMove(Square target)
	{
		if ( !canSit(target) )
			return null;
		
		if ( squaresOnAxes( location, target ) &&
			 !pieceInTheMiddle( location, target ) )
		{
			Move legalMove=new Move(location, target);
			return (!kingInCheckAfterMove(legalMove)) ? legalMove : null;
		}
		
		return null;
	}
	
	@Override
	public char getHashEncoding()
	{
		return ( color==PiecesColor.WHITE ) ? 'r' : 'R';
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
				{  0,  0,  0,  0,  0,  0,  0,  0 },
				{  5, 10, 10, 10, 10, 10, 10,  5 },
				{ -5,  0,  0,  0,  0,  0,  0, -5 },
				{ -5,  0,  0,  0,  0,  0,  0, -5 },
				{ -5,  0,  0,  0,  0,  0,  0, -5 },
				{ -5,  0,  0,  0,  0,  0,  0, -5 },
				{ -5,  0,  0,  0,  0,  0,  0, -5 },
				{  0,  0,  0,  5,  5,  0,  0,  0 }
		};
}
