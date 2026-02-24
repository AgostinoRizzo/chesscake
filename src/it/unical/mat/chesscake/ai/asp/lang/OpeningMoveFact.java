/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.lang;

import it.unical.mat.chesscake.core.gameplay.ReasoningStatement;
import it.unical.mat.embasp.languages.Id;
import it.unical.mat.embasp.languages.Param;

/**
 * @author Agostino
 *
 */

@Id("openingMove")
public class OpeningMoveFact implements ReasoningStatement
{
	@Param(0)
	private String openingName;
	@Param(1)
	private int rowfrom;
	@Param(2)
	private int colfrom;
	@Param(3)
	private int rowTo;
	@Param(4)
	private int colTo;
	
	public String getOpeningName()
	{
		return openingName;
	}
	public void setOpeningName(String openingName)
	{
		this.openingName = openingName;
	}
	public int getRowfrom()
	{
		return rowfrom;
	}
	public void setRowfrom(int rowfrom)
	{
		this.rowfrom = rowfrom;
	}
	public int getColfrom()
	{
		return colfrom;
	}
	public void setColfrom(int colfrom)
	{
		this.colfrom = colfrom;
	}
	public int getRowTo()
	{
		return rowTo;
	}
	public void setRowTo(int rowTo)
	{
		this.rowTo = rowTo;
	}
	public int getColTo()
	{
		return colTo;
	}
	public void setColTo(int colTo)
	{
		this.colTo = colTo;
	}
	@Override
	public String getDescription()
	{
		return "! - Opening matching: \""+openingName+"\".";
	}	
}
