/**
 * 
 */
package it.unical.mat.chesscake.gui.animation;

/**
 * @author Agostino
 *
 */
public interface Animation
{
	public void start();
	public void update( final int dt );
	public void onStart();
	public void onFinish();
	public boolean enabled();
	
}
