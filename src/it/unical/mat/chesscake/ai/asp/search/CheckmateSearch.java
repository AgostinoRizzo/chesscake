/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.search;

import it.unical.mat.chesscake.core.objects.PiecesColor;

/**
 * @author Agostino
 *
 */
public class CheckmateSearch
{
	private int depth=0;
	private PiecesColor subjectColor=PiecesColor.WHITE;
	
	public CheckmateSearch( final int depth, final PiecesColor subjectColor )
	{
		this.depth=depth;
		this.subjectColor=subjectColor;
	}
	
	public int getDepth()
	{
		return depth;
	}
	public void setDepth(int depth)
	{
		this.depth = depth;
	}
	public PiecesColor getSubjectColor()
	{
		return subjectColor;
	}
	public void setSubjectColor(PiecesColor subjectColor)
	{
		this.subjectColor = subjectColor;
	}
}
