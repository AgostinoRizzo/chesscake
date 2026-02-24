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
@Id("overloadDescription")
public class OverloadTacticFact implements TacticFact
{
	@Param(0)
	private int rowSubject;
	@Param(1)
	private int colSubject;
	@Param(2)
	private int row1;
	@Param(3)
	private int col1;
	@Param(4)
	private int row2;
	@Param(5)
	private int col2;
	
	public String getTacticName()
	{
		return "fork";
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
	public int getRow1()
	{
		return row1;
	}
	public void setRow1(int row1)
	{
		this.row1 = row1;
	}
	public int getCol1()
	{
		return col1;
	}
	public void setCol1(int col1)
	{
		this.col1 = col1;
	}
	public int getRow2()
	{
		return row2;
	}
	public void setRow2(int row2)
	{
		this.row2 = row2;
	}
	public int getCol2()
	{
		return col2;
	}
	public void setCol2(int col2)
	{
		this.col2 = col2;
	}

	@Override
	public String getDescription()
	{
		final Square subjectLocation=new Square( rowSubject-1, colSubject-1 );
		final Square location1=new Square(row1-1, col1-1);
		final Square location2=new Square(row2-1, col2-1);
		return ("! - Tactic application: \"overload\""+" by piece in "+subjectLocation+" to pieces in "+location1+" and "+location2 );
	}

	@Override
	public boolean equals( Object obj )
	{
		if ( this==obj )
			return true;
		else if ( obj instanceof OverloadTacticFact )
		{
			final OverloadTacticFact other=(OverloadTacticFact) obj;
			return ( this.rowSubject==other.rowSubject && this.colSubject==other.colSubject &&
					 ( (this.row1==other.row1 && this.col1==other.col1 &&
					    this.row2==other.row2 && this.col2==other.col2) ||
					   (this.row1==other.row2 && this.col1==other.col2 &&
						this.row2==other.row1 && this.col2==other.col1) ) );	
		}
		return false;
	}
}
