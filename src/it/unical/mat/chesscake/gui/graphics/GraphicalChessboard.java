/**
 * 
 */
package it.unical.mat.chesscake.gui.graphics;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import it.unical.mat.chesscake.core.gameplay.Match;
import it.unical.mat.chesscake.core.objects.Chessboard;
import it.unical.mat.chesscake.core.objects.ChessboardItem;
import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.Piece;
import it.unical.mat.chesscake.core.objects.Square;
import it.unical.mat.chesscake.gui.animation.AnimationDrawer;
import it.unical.mat.chesscake.gui.animation.ChessboardRotation;
import it.unical.mat.chesscake.gui.animation.PieceMovement;
import it.unical.mat.chesscake.gui.application.DrawingConfig;
import it.unical.mat.chesscake.gui.application.Resources;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.transform.Rotate;

/**
 * @author Agostino
 *
 */
public class GraphicalChessboard implements AnimationDrawer
{
	private static final int SIZE;
	
	private Canvas canvas=null;
	private boolean flip=false;
	private ChessboardRotation chessboardRotation=null;
	private GraphicalSquare[][] graphicalBoard=null;
	
	private Lock lock=new ReentrantLock();
	private Condition animationsCompleteCond=lock.newCondition();
	
	static
	{
		Match.getInstance().aquireLock();
		SIZE=Match.getInstance().getChessboard().getSize();
		Match.getInstance().releaseLock();
	}
	
	public GraphicalChessboard( Canvas canvas )
	{
		this.canvas=canvas;
		chessboardRotation=new ChessboardRotation( canvas, this );
		graphicalBoard=new GraphicalSquare[SIZE][SIZE];
		
		int c;
		for( int r=0; r<SIZE; ++r )
			for( c=0; c<SIZE; ++c )
				graphicalBoard[r][c]=new GraphicalSquare( r, c, this );
	}
	
	public void init()
	{
		int c;
		for( int r=0; r<SIZE; ++r )
			for( c=0; c<SIZE; ++c )
				graphicalBoard[r][c].init();
	}
	
	public void flip()
	{
		flip=!flip;
		chessboardRotation.setFlip( flip );
		chessboardRotation.start();
	}
	
	public void draw()
	{
		lock.lock();
		//Match.getInstance().aquireLock();
		
		GraphicsContext gc=canvas.getGraphicsContext2D();
		gc.clearRect( 0, 0, canvas.getWidth(), canvas.getHeight() );
		gc.drawImage( Resources.CHESSBOARD_DRAWABLE, 0, 0 );
		
		Chessboard< ChessboardItem > chessboard=Match.getInstance().getChessboard();
		List< GraphicalSquare > movingPieces=new ArrayList<>();
		
		int x,y;
		int r,c;
		
		for( ChessboardItem item : chessboard )
		{	
			x=c=item.getLocation().getCol();
			y=r=item.getLocation().getRow();
				
			Hightlight h=graphicalBoard[r][c].getHighlight();
				
			if ( h!=Hightlight.NONE ||
				 !graphicalBoard[r][c].moving() )
			{
				x=(x*DrawingConfig.CHESSBOARD_SQUARE_SIZE)+DrawingConfig.CHESSBOARD_MARGIN;
				y=(y*DrawingConfig.CHESSBOARD_SQUARE_SIZE)+DrawingConfig.CHESSBOARD_MARGIN;
					
				if ( h!=Hightlight.NONE )
					gc.drawImage( Resources.getHighlightDrawable( h ), x, y );
			} 
				
			if ( item instanceof Piece )
			{
				if ( graphicalBoard[r][c].moving() || graphicalBoard[r][c].hasAnimation() )
					movingPieces.add( graphicalBoard[r][c] );
				else
					drawPiece( gc, (Piece) item, x, y );
			}
		}
		
		for( GraphicalSquare gs : movingPieces )
		{
			x=(int) gs.getGraphicalX();
			y=(int) gs.getGraphicalY();
			drawPiece( gc, gs.getPiece(), x, y );
		}
		
		//Match.getInstance().releaseLock();
		lock.unlock();
	}
	
	@Override
	public void onAnimationUpdate()
	{
		draw();
		lock.lock();
		animationsCompleteCond.signalAll();
		lock.unlock();
	}
	
	public GraphicalSquare getSquare( final int r, final int c )
	{
		return graphicalBoard[r][c];
	}
	
	public void onPieceSelected( final int r, final int c )
	{
		deselectAllSquares();
		selectPiece( r, c );
		highlightTargetSquares( r, c );
		draw();
	}
	
	public void onPieceMoved( final double x, final double y )
	{
		int c;
		for( int r=0; r<SIZE; ++r )
			for( c=0; c<SIZE; ++c )
				if ( graphicalBoard[r][c].selected() )
				{
					graphicalBoard[r][c].setGraphicalCoords( x-DrawingConfig.CHESSBOARD_SQUARE_SIZE_2, 
															 y-DrawingConfig.CHESSBOARD_SQUARE_SIZE_2 );
					graphicalBoard[r][c].pick();
					draw();
					return;
				}
	}
	
	public boolean onPieceDropped( final int r, final int c )
	{
		int ic;
		boolean ans=false;
		for( int ir=0; ir<SIZE; ++ir )
			for( ic=0; ic<SIZE; ++ic )
				if ( graphicalBoard[ir][ic].moving() )
				{
					if ( graphicalBoard[ir][ic].drop( r, c ) )
					{
						ans=true;
						highlightMove( new Move( new Square(ir, ic), new Square(r, c) ) );
					} else
						deselectAllSquares();
					draw();
				}
		return ans;
	}
	
	private void selectPiece( final int r, final int c )
	{
		if ( graphicalBoard[r][c].hasPiece() && graphicalBoard[r][c].hasLegalMoves() &&
			 graphicalBoard[r][c].getPiece().getColor()==Match.getInstance().getTurn() )
			graphicalBoard[r][c].select();
	}
	
	public void deselectAllSquares()
	{
		int c;
		for( int r=0; r<SIZE; ++r )
			for( c=0; c<SIZE; ++c )
				graphicalBoard[r][c].deselect();
	}
	
	public void highlightMove( final Move m )
	{
		deselectAllSquares();
		final Square from=m.getFrom();
		final Square to=m.getTo();
		graphicalBoard[from.getRow()][from.getCol()].setHighlight( Hightlight.YELLOW );
		graphicalBoard[to.getRow()][to.getCol()].setHighlight( Hightlight.YELLOW );
	}
	
	public void highlightSquare( final int r, final int c, final Hightlight h )
	{
		graphicalBoard[r][c].setHighlight( h );
		draw();
	}
	
	private void highlightTargetSquares( final int startR, final int startC )
	{
		if ( graphicalBoard[startR][startC].selected() )
		{
			Piece movingPiece=graphicalBoard[startR][startC].getPiece();
			if ( movingPiece!=null )
			{
				List< Move > allLegalMoves=movingPiece.allLegalMoves();
				
				for( Move legalMove : allLegalMoves )
				{
					Square to=legalMove.getTo();
					graphicalBoard[to.getRow()][to.getCol()].setHighlight( Hightlight.GREEN );
				}
			}
		}
	}
	
	private void drawPiece( GraphicsContext gc, final Piece p, final int x, final int y )
	{
		if ( flip )
		{
			gc.save();
			rotateGraphicsContext( gc, canvas.getRotate(), 
					x+DrawingConfig.CHESSBOARD_SQUARE_SIZE_2, y+DrawingConfig.CHESSBOARD_SQUARE_SIZE_2 );
			gc.drawImage( Resources.getPieceDrawable( p ), x, y );
			gc.restore();
		}
		else
			gc.drawImage( Resources.getPieceDrawable( p ), x, y );
	}
	
	public boolean animationsRunning()
	{
		int c;
		for( int r=0; r<SIZE; ++r )
			for( c=0; c<SIZE; ++c )
			{
				PieceMovement anim=graphicalBoard[r][c].getMovementAnimation();
				if ( anim!=null && anim.isRunning() )
					return true;
			}
		return false;
	}
	
	public void waitAnimationsComplete()
	{
		lock.lock();
		while( animationsRunning() )
			try
			{
				animationsCompleteCond.await();
			} catch (InterruptedException e)
			{
				e.printStackTrace();
			}
		lock.unlock();
	}
	
	private static void rotateGraphicsContext( GraphicsContext gc, double angle, double px, double py )
	{
		Rotate r=new Rotate( angle, px, py );
		gc.setTransform( r.getMxx(), r.getMyx(), r.getMxy(), 
						 r.getMyy(), r.getTx(), r.getTy() );
	}
}
