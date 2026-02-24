/**
 * 
 */
package it.unical.mat.chesscake.gui.graphics;

import java.util.List;

import it.unical.mat.chesscake.core.gameplay.Match;
import it.unical.mat.chesscake.core.objects.ChessboardItem;
import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.Piece;
import it.unical.mat.chesscake.core.objects.Square;
import it.unical.mat.chesscake.gui.animation.PieceMovement;
import it.unical.mat.chesscake.gui.application.DrawingConfig;

/**
 * @author Agostino
 *
 */
public class GraphicalSquare
{
	private int r,c;
	private double x,y;
	private Hightlight highlight=Hightlight.NONE;
	private boolean moving=false;
	private boolean selected=false;
	private PieceMovement movementAnimation=null;
	private GraphicalChessboard graphicalChessboard=null;
	
	
	public GraphicalSquare( final int r, final int c, GraphicalChessboard graphicalChessboard )
	{
		this.r=r;
		this.c=c;
		this.graphicalChessboard=graphicalChessboard;
	}
	
	public void init()
	{
		highlight=Hightlight.NONE;
	}
	
	public void setHighlight(Hightlight highlight)
	{
		this.highlight = highlight;
	}
	
	public Hightlight getHighlight()
	{
		return highlight;
	}
	
	public boolean hasPiece()
	{
		try
		{
			Match.getInstance().aquireLock();
			return ( Match.getInstance().getChessboard().
					getItem( new Square(r, c) ) instanceof Piece );
		}
		finally
		{
			Match.getInstance().releaseLock();
		}
	}
	
	public Piece getPiece()
	{
		try
		{
			Match.getInstance().aquireLock();
			if ( !hasPiece() )
				return null;
			return ( (Piece) Match.getInstance().getChessboard().getItem( new Square(r, c) ) );
		}
		finally
		{
			Match.getInstance().releaseLock();
		}
	}
	
	public boolean hasLegalMoves()
	{
		try
		{
			Match.getInstance().aquireLock();
			ChessboardItem item=Match.getInstance().getChessboard().getItem( new Square(r, c) );
			
			if ( item instanceof Piece )
				return ( !( (Piece)item ).allLegalMoves().isEmpty() );
			return false;
		}
		finally
		{
			Match.getInstance().releaseLock();
		}
	}
	
	public boolean hasAnimation()
	{
		return ( movementAnimation!=null && movementAnimation.isRunning() );
	}
	
	public boolean moving()
	{
		return moving;
	}
	
	public void pick()
	{
		moving=true;
	}
	
	public boolean drop( final int r, final int c )
	{
		moving=false;
		
		Piece droppingPiece=getPiece();
		if ( droppingPiece!=null )
		{
			final List< Move > allLegalMoves=droppingPiece.allLegalMoves();
			final Square to=new Square( r, c );
			
			for( final Move legalMove : allLegalMoves )
				if ( to.equals( legalMove.getTo() ) )
				{
					Match.getInstance().apply( legalMove );
					return true;
				}
		}
		return false;
	}
	
	public boolean selected()
	{
		return selected;
	}
	
	public void select()
	{
		selected=true;
		highlight=Hightlight.YELLOW;
	}
	
	public void deselect()
	{
		selected=false;
		highlight=Hightlight.NONE;
	}
	
	public void setGraphicalCoords( final double x, final double y )
	{
		this.x=x;
		this.y=y;
	}
	
	public double getGraphicalX()
	{
		return x;
	}
	
	public double getGraphicalY()
	{
		return y;
	}
	
	public int getRow()
	{
		return r;
	}
	
	public int getCol()
	{
		return c;
	}
	
	public void initNewMovementAnimation( final Square from, final Square to )
	{
		this.setGraphicalCoords( getGraphicalCoordFromIndex(from.getCol()), 
								 getGraphicalCoordFromIndex(from.getRow()) );
		if ( movementAnimation!=null )
			movementAnimation.stop();
		movementAnimation=new PieceMovement( this, graphicalChessboard, 
											 getGraphicalCoordFromIndex(to.getCol()), 
											 getGraphicalCoordFromIndex(to.getRow()));
		movementAnimation.start();
	}
	
	public PieceMovement getMovementAnimation()
	{
		return movementAnimation;
	}
	
	public static int getGraphicalCoordFromIndex( final int i )
	{
		return ( (i*DrawingConfig.CHESSBOARD_SQUARE_SIZE)+DrawingConfig.CHESSBOARD_MARGIN );
	}
}
