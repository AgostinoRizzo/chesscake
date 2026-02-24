/**
 * 
 */
package it.unical.mat.chesscake.gui.animation;

/**
 * @author Agostino
 *
 */
public abstract class AbstractAnimation implements Animation
{
	private AnimationManager manager=null;
	private Animatable animatable=null;
	
	public AbstractAnimation( AnimationManager _manager, Animatable _animatable )
	{
		this.manager=_manager;
		this.animatable=_animatable;
	}
	
	@Override
	public void onStart()
	{
		manager.onUpdate();
	}
	
	@Override
	public void onFinish()
	{
		
	}
	
	@Override
	public void update(int dt)
	{
		animatable.onAnimationUpdate( this );
	}
}
