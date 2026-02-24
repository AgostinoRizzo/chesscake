/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.lang;

import java.util.ArrayList;
import java.util.List;

import it.unical.mat.chesscake.core.objects.Move;

/**
 * @author Agostino
 *
 */
public class LookAheadSolution
{
	List< Move > moves=new ArrayList<>();
	EvaluationValue value=new EvaluationValue();
	
	public List< Move > getMoves()
	{
		return moves;
	}
	
	public EvaluationValue getValue()
	{
		return value;
	}
	
	public void addMove(Move move)
	{
		this.moves.add(move);
	}
	
	public void setValue(EvaluationValue value)
	{
		this.value = value;
	}
}
