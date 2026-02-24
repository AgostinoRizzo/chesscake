/**
 * 
 */
package it.unical.mat.chesscake.gui.animation;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import it.unical.mat.chesscake.gui.graphics.GraphicalSquare;
import javafx.animation.AnimationTimer;

/**
 * @author Agostino
 *
 */
public class PieceMovement extends AnimationTimer
{
	public static final double ANIMATION_RATE = 10.0f;
	
	private GraphicalSquare graphicalSquare=null;
	private AnimationDrawer drawer=null;
	private double xTarget,yTarget;
	private double xDelta, yDelta;
	private boolean running=false;
	
	private Lock lock=new ReentrantLock();

	public PieceMovement( GraphicalSquare graphicalSquare, AnimationDrawer drawer, 
						  final int xTarget, final int yTarget )
	{
		this.graphicalSquare=graphicalSquare;
		this.drawer=drawer;
		this.xTarget=xTarget;
		this.yTarget=yTarget;
		
		final double xCurr=this.graphicalSquare.getGraphicalX();
		final double yCurr=this.graphicalSquare.getGraphicalY();
		final double maxLength=Math.max( Math.abs( xTarget-xCurr ), 
										 Math.abs( yTarget-yCurr ) );
		
		this.xDelta= getCoordDelta( xCurr, this.xTarget, maxLength );
		this.yDelta= getCoordDelta( yCurr, this.yTarget, maxLength );
	}
	
	@Override
	public void handle(long now)
	{
		if ( coordOutOfBound( graphicalSquare.getGraphicalX(), xTarget, xDelta) ||
			 coordOutOfBound( graphicalSquare.getGraphicalY(), yTarget, yDelta) )
		{
			stop();
			graphicalSquare.setGraphicalCoords( xTarget, yTarget );
			setRunning(false);
			drawer.onAnimationUpdate();
		}
		else
		{
			setRunning(true);
			graphicalSquare.setGraphicalCoords
				( graphicalSquare.getGraphicalX()+xDelta, graphicalSquare.getGraphicalY()+yDelta );
			if ( !coordOutOfBound( graphicalSquare.getGraphicalX(), xTarget, xDelta) &&
				 !coordOutOfBound( graphicalSquare.getGraphicalY(), yTarget, yDelta) )
				drawer.onAnimationUpdate();
		}
		
	}
	
	public boolean isRunning()
	{
		try
		{	
			lock.lock();
			return running;
		} 
		finally 
		{
			lock.unlock();
		}
	}
	
	private void setRunning( boolean running )
	{
		lock.lock();
		this.running = running;
		lock.unlock();
	}
	
	private static double getCoordDelta( final double coordFrom, final double coordTo, final double maxLength )
	{
		return ANIMATION_RATE*(coordTo-coordFrom)/maxLength;
	}
	
	private static boolean coordOutOfBound( final double coord, final double bound, final double delta )
	{
		if ( delta==0.0f )
			return false;
		if ( delta>0.0f )
			return (coord>=bound);
		return (coord<=bound);
	}

}
