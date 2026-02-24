/**
 * 
 */
package it.unical.mat.chesscake.gui.application;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import it.unical.mat.chesscake.core.gameplay.Match;

/**
 * @author Agostino
 *
 */
public class MatchAssistant extends Thread
{
	private MainWindow window=null;
	private boolean canPlay=false;
	private Lock lock=new ReentrantLock();
	private Condition playCondition=lock.newCondition();
	
	public MatchAssistant( MainWindow window )
	{
		this.window=window;
	}
	
	@Override
	public void run()
	{
		lock.lock();
		while(true)
		{
			while( !canPlay )
				try
					{ playCondition.await(); } 
				catch (InterruptedException e)
					{ e.printStackTrace(); }
			window.waitAnimationsComplete();
			try
			{
				sleep(1000);
			} catch (InterruptedException e)
			{
				e.printStackTrace();
			}
			canPlay=false;
			Match.getInstance().ASPAgentPlay( window );
		}
	}
	
	public void nextPlay()
	{
		lock.lock();
		canPlay=true;
		playCondition.signalAll();
		lock.unlock();
	}
}
