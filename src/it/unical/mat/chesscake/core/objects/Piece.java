/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

import java.util.ArrayList;
import java.util.List;

import it.unical.mat.chesscake.core.gameplay.Play;

/**
 * @author Agostino
 *
 */
public abstract class Piece implements ChessboardItem 
{
	protected PiecesColor  color=null;
	protected Square location=null;
	protected Chessboard< ChessboardItem > chessboard=null;
	
	private static boolean kingInCheckAfterMoveCall=false;
	protected static final int[][] PLACEMENT_TABLE_BONUSES=null;	
	
	public Piece( final PiecesColor color, Chessboard< ChessboardItem > chessboard ) 
	{
		this.color=color;
		this.chessboard=chessboard;
	}
	
	public Piece( final PiecesColor color, final Square location, Chessboard< ChessboardItem > chessboard ) 
	{
		StandardChessboard.assertIntoClassicChessboardLimits( location );
		this.color=color;
		this.location=location;
		this.chessboard=chessboard;
	}
	
	@Override
	public Square getLocation() 
	{ return location.clone(); }

	@Override
	public void setLocation( final Square location ) 
	{
		StandardChessboard.assertIntoClassicChessboardLimits( location );
		this.location=location.clone();
	}
	
	public boolean isLocated() 
	{ return location!=null; }
	
	public void takeOut()
	{ location=null; }
	
	public PiecesColor getColor()
	{ return color; }
	
	public abstract PieceType getType();
	public abstract int       getScore();
	public abstract Move      legalMove( final Square target );
	public abstract int       getPlacementBonus();
	
	public List< Move > allLegalMoves()
	{
		List< Move > allMoves=new ArrayList<>();
		if ( chessboard==null )
			return allMoves;
		
		for( ChessboardItem targetItem : chessboard )
		{
			Move newMove=legalMove( targetItem.getLocation() );
			if ( newMove!=null )
				allMoves.add( newMove );
		}
		return allMoves;
	}
	
	public boolean canSit( final Square target )
	{ 
		if ( chessboard==null || location.equals(target) )
			return false;
		
		ChessboardItem targetItem=chessboard.getItem(target);
		if ( targetItem instanceof Piece )
		{
			Piece p=(Piece) targetItem;
			return ( p.color!=this.color );
		}
		return true;
	}
	
	public boolean enemyBusySquare( final Square square )
	{
		if ( chessboard==null )
			return false;
		
		ChessboardItem item=chessboard.getItem(square);
		if ( item instanceof Piece )
		{
			Piece p=(Piece) item;
			return ( p.color!=this.color );
		}
		
		return false;
	}
	
	public boolean emptyCell( final Square square )
	{
		if ( chessboard==null )
			return true;
		return ( chessboard.getItem(square) instanceof EmptyTile );
	}
	
	public boolean pieceInTheMiddle( final Square from, final Square to )
	{
		if ( chessboard==null || from.equals(to) )
			return false;
		
		if ( squaresOnAxes( from, to ) || squaresOnDiagonals( from,  to ) )
		{
			final int rowDiff=to.row-from.row;
			final int colDiff=to.col-from.col;
			
			final int rowStep= (rowDiff!=0) ? rowDiff/Math.abs(rowDiff) : 0;
			final int colStep= (colDiff!=0) ? colDiff/Math.abs(colDiff) : 0;
		
			Square currSquare=new Square( from );
			currSquare.row+=rowStep;
			currSquare.col+=colStep;
		
			while( !currSquare.equals(to) )
			{
				if( chessboard.getItem( currSquare ) instanceof Piece )
					return true;
				currSquare.row+=rowStep;
				currSquare.col+=colStep;
			}
		}

		return false;
	}
	
	protected boolean kingInCheckAfterMove( final Move m )
	{
		if ( kingInCheckAfterMoveCall )
			return false;
		
		ChessboardItem item=chessboard.getItem( m.getFrom() );
		boolean ans=false;
		
		if ( item instanceof Piece )
		{
			Piece movingPiece=(Piece) item;
			Piece eatenPiece=chessboard.apply(m);
			Play play=new Play(m, eatenPiece, movingPiece.getColor());
			
			kingInCheckAfterMoveCall=true;
			
			ans=chessboard.getEvaluator
					( movingPiece.getColor() ).kingInCheck();
			
			kingInCheckAfterMoveCall=false;
			
			Move undoMove=play.getMove();
			undoMove.reverse();
			undoMove.apply(chessboard);
			undoMove.reverse();
			if ( eatenPiece!=null )
				chessboard.setItem( undoMove.getTo(), eatenPiece );
		}
		
		return ans;
	}
	
	public static boolean squaresOnAxes( final Square square1, final Square square2 )
	{
		return ( square1.row==square2.row||square1.col==square2.col );
	}
	
	public static boolean squaresOnDiagonals( final Square square1, final Square square2 )
	{
		return ( Math.abs( square1.row-square2.row ) == Math.abs( square1.col-square2.col ) );
	}
	
	public static boolean adjacentSquares( final Square square1, final Square square2 )
	{
		return ( Math.abs( square1.row-square2.row )<=1 && Math.abs( square1.col-square2.col )<=1 );
	}
	
	public static Piece create( final PiecesColor color, final PieceType type, Chessboard< ChessboardItem > chessboard )
	{
		switch ( type )
		{
		case PAWN:   return new Pawn  ( color, chessboard );
		case KNIGHT: return new Knight( color, chessboard );
		case BISHOP: return new Bishop( color, chessboard );
		case ROOK:   return new Rook  ( color, chessboard );
		case QUEEN:  return new Queen ( color, chessboard );
		case KING:   return new King  ( color, chessboard );
		default: return null;
		}
	}
	
}
