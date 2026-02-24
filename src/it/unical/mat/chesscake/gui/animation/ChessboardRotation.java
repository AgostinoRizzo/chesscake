/**
 * 
 */
package it.unical.mat.chesscake.gui.animation;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;

/**
 * @author Agostino
 *
 */
public class ChessboardRotation extends AnimationTimer
{
	public static final double DELTA = 10.0f;
	
	private Canvas chessboardCanvas=null;
	private boolean flip=false;
	private AnimationDrawer drawer=null;
	
	public ChessboardRotation( Canvas chessboardCanvas, AnimationDrawer drawer  )
	{
		this.chessboardCanvas=chessboardCanvas;
		this.drawer=drawer;
	}
	
	public void setFlip( boolean flip )
	{
		this.flip = flip;
	}
	
	@Override
	public void handle( long now )
	{
		double target= (flip) ? 180.0f : 0.0f;
		
		double currRot=chessboardCanvas.getRotate();
		if ( currRot==target )
		{
			stop();
			return;
		}
		
		double step=(target-currRot);
		step/=Math.abs(step);
		
		chessboardCanvas.setRotate( currRot+(DELTA*step) );
		drawer.onAnimationUpdate();
	}

}
