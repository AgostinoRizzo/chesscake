/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.lang;

import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.Square;
import it.unical.mat.embasp.languages.Id;
import it.unical.mat.embasp.languages.Param;

/**
 * @author Agostino
 *
 */
@Id("reduce")
public class ASPReduceMoveFact
{
	@Param(0)
	private int r_from;
	@Param(1)
	private int c_from;
	@Param(2)
	private int r_to;
	@Param(3)
	private int c_to;
	
	public int getR_from()
	{
		return r_from;
	}
	public void setR_from(int r_from)
	{
		this.r_from = r_from;
	}
	public int getC_from()
	{
		return c_from;
	}
	public void setC_from(int c_from)
	{
		this.c_from = c_from;
	}
	public int getR_to()
	{
		return r_to;
	}
	public void setR_to(int r_to)
	{
		this.r_to = r_to;
	}
	public int getC_to()
	{
		return c_to;
	}
	public void setC_to(int c_to)
	{
		this.c_to = c_to;
	}
	
	public Move getMove()
	{
		final Square from=new Square(r_from-1, c_from-1);
		final Square to=new Square(r_to-1, c_to-1);
		return new Move(from, to);
	}
}
