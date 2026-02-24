/**
 * 
 */
package it.unical.mat.chesscake.gui.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author Agostino
 *
 */
public class AnimationManager extends Thread
{
	public static final int UPDATE_RATE = 10;
	
	private List< Animation > animations=null;
	private boolean onUpdate=false;
	
	private Lock lock=new ReentrantLock();
	private Condition updateCond=lock.newCondition();
	
	public AnimationManager()
	{
		animations=new ArrayList<>();
	}
	
	public void addAnimation( Animation anim )
	{
		animations.add( anim );
	}
	
	public void onUpdate()
	{
		lock.lock();
		onUpdate=true;
		updateCond.signalAll();
		lock.unlock();
	}
	
	@Override
	public void run()
	{		
		while( true )
			try
			{
				lock.lock();
				
				while( !onUpdate )
					updateCond.await();
				onUpdate=false;
				
				for( Animation anim : animations )
				{
					anim.update( UPDATE_RATE );
					if ( anim.enabled() )
						onUpdate=true;
				}
						
				lock.unlock();
				
				sleep( UPDATE_RATE );
				
			} catch ( InterruptedException e) {
				e.printStackTrace();
			}
	}
}
