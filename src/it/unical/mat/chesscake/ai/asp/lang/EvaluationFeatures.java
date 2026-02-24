/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.lang;

/**
 * @author Agostino
 *
 */
public class EvaluationFeatures
{
	private int myIsolatedPawns;
	private int enemyIsolatedPawns;
	
	private int myDoubledPawns;
	private int enemyDoubledPawns;
	
	private int myConnectedPawns;
	private int enemyConnectedPawns;
	
	private int myBishopPair;
	private int enemyBishopPair;
	
	private int myCenterControl;
	private int enemyCenterControl;
	
	
	public int getMyCenterControl()
	{
		return myCenterControl;
	}
	public void setMyCenterControl(int myCenterControl)
	{
		this.myCenterControl = myCenterControl;
	}
	public int getEnemyCenterControl()
	{
		return enemyCenterControl;
	}
	public void setEnemyCenterControl(int enemyCenterControl)
	{
		this.enemyCenterControl = enemyCenterControl;
	}
	public int getMyDoubledPawns()
	{
		return myDoubledPawns;
	}
	public void setMyDoubledPawns(int myDoubledPawns)
	{
		this.myDoubledPawns = myDoubledPawns;
	}
	public int getEnemyDoubledPawns()
	{
		return enemyDoubledPawns;
	}
	public void setEnemyDoubledPawns(int enemyDoubledPawns)
	{
		this.enemyDoubledPawns = enemyDoubledPawns;
	}
	public int getMyConnectedPawns()
	{
		return myConnectedPawns;
	}
	public void setMyConnectedPawns(int myConnectedPawns)
	{
		this.myConnectedPawns = myConnectedPawns;
	}
	public int getEnemyConnectedPawns()
	{
		return enemyConnectedPawns;
	}
	public void setEnemyConnectedPawns(int enemyConnectedPawns)
	{
		this.enemyConnectedPawns = enemyConnectedPawns;
	}
	public int getMyIsolatedPawns()
	{
		return myIsolatedPawns;
	}
	public void setMyIsolatedPawns(int myIsolatedPawns)
	{
		this.myIsolatedPawns = myIsolatedPawns;
	}
	public int getEnemyIsolatedPawns()
	{
		return enemyIsolatedPawns;
	}
	public void setEnemyIsolatedPawns(int enemyIsolatedPawns)
	{
		this.enemyIsolatedPawns = enemyIsolatedPawns;
	}
	public int getMyBishopPair()
	{
		return myBishopPair;
	}
	public void setMyBishopPair(int myBishopPair)
	{
		this.myBishopPair = myBishopPair;
	}
	public int getEnemyBishopPair()
	{
		return enemyBishopPair;
	}
	public void setEnemyBishopPair(int enemyBishopPair)
	{
		this.enemyBishopPair = enemyBishopPair;
	}

}
