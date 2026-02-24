/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.lang;

import it.unical.mat.chesscake.core.objects.Square;
import it.unical.mat.embasp.languages.Id;
import it.unical.mat.embasp.languages.Param;

/**
 * @author Agostino
 *
 */
@Id("threadedDescription")
public class ThreadedTacticFact implements TacticFact
{
	@Param(0)
	private int rowSubject;
	@Param(1)
	private int colSubject;
	
	public String getTacticName()
	{
		return "threaded";
	}
	
	@Override
	public String getDescription()
	{
		final Square subjectLocation=new Square( rowSubject-1, colSubject-1 );
		return ("! - Tactic application: \"threaded\""+" by piece in "+subjectLocation );
	}

	public int getRowSubject()
	{
		return rowSubject;
	}

	public void setRowSubject(int rowSubject)
	{
		this.rowSubject = rowSubject;
	}

	public int getColSubject()
	{
		return colSubject;
	}

	public void setColSubject(int colSubject)
	{
		this.colSubject = colSubject;
	}
	
	@Override
	public boolean equals(Object obj)
	{
		if ( this==obj )
			return true;
		else if ( obj instanceof ThreadedTacticFact )
		{
			final ThreadedTacticFact other=(ThreadedTacticFact) obj;
			return ( this.rowSubject==other.rowSubject && this.colSubject==other.colSubject );	
		}
		return false;
	}
}
