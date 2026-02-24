/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.lang;

import it.unical.mat.chesscake.core.objects.Move;

/**
 * @author Agostino
 *
 */
public class Solution
{
	Move move=null;
	LevelWeightStack value=null;
	
	public Move getMove()
	{
		return move;
	}
	
	public LevelWeightStack getValue()
	{
		return value;
	}
	
	public void setMove(Move move)
	{
		this.move = move;
	}
	
	public void setValue(LevelWeightStack value)
	{
		this.value = value;
	}
	
}
