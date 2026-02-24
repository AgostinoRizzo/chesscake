/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public class Pawn extends Piece 
{
	public Pawn( final PiecesColor color, Chessboard< ChessboardItem > chessboard ) 
	{ super(color, chessboard);	}
	
	public Pawn( final PiecesColor color, final Square location, Chessboard< ChessboardItem > chessboard ) 
	{ super(color, location, chessboard); }
	
	@Override
	public PieceType getType() 
	{ return PieceType.PAWN; }
	
	@Override
	public int getScore() 
	{ return 1; }

	@Override
	public Move legalMove(Square target)
	{
		if ( !canSit(target) )
			return null;
		
		Move legalMove=null;
		final int step= (color==PiecesColor.WHITE) ? -1 : 1;
		
		if ( location.col==target.col && emptyCell(target) )
		{
			if ( target.row==location.row+step ) 
				legalMove=new Move(location, target);
			else
			{
				final int startingRow= (color==PiecesColor.WHITE) ? 6 : 1;
				if ( location.row==startingRow &&
					 target.row==location.row+(step*2) &&
					 !pieceInTheMiddle( location, target ) )
					legalMove=new Move(location, target);
			}
		}
		else if ( target.row==location.row+step && 
				  ( target.col==location.col-1 || target.col==location.col+1 ) &&
				  enemyBusySquare( target ) )
			legalMove=new Move(location, target);
		
		return (legalMove!=null && !kingInCheckAfterMove(legalMove)) ? legalMove : null;
	}
	
	@Override
	public char getHashEncoding()
	{
		return ( color==PiecesColor.WHITE ) ? 'p' : 'P';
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
				{ 50, 50, 50, 50, 50, 50, 50, 50 },
				{ 10, 10, 20, 30, 30, 20, 10, 10 },
				{  5,  5, 10, 25, 25, 10,  5,  5 },
				{  0,  0,  0, 20, 20,  0,  0,  0 },
				{  5, -5,-10,  0,  0,-10, -5,  5 },
				{  5, 10, 10,-20,-20, 10, 10,  5 },
				{  0,  0,  0,  0,  0,  0,  0,  0 }
		};
}
