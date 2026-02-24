/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public class Square 
{
	protected int row;
	protected int col;
	
	
	public Square()
	{ this.row=this.col=0; }
	
	public Square( final Square square ) 
	{
		this.row = square.row;
		this.col = square.col;
	}
	
	public Square( final int row, final int col ) 
	{
		this.row = row;
		this.col = col;
	}
	
	public int getRow() 
	{ return row; }
	
	public int getCol() 
	{ return col; }
	
	public void setRow( final int row )
	{
		this.row = row;
	}
	
	public void setCol( final int col )
	{
		this.col = col;
	}
	
	public Square clone()
	{ return new Square( this.row, this.col ); }
	
	@Override
	public boolean equals(Object obj)
	{
		if ( obj instanceof Square )
		{
			Square other=(Square) obj;
			return ( this.row==other.row && this.col==other.col );
		}
		return false;
	}
	
	@Override
	public String toString()
	{
		return (char)('a'+col)+Integer.toString(7-row+1);
	}
	
	public static Square getStandardSquare( final String notation )
	{
		if ( notation.length()<2 )
			throw new RuntimeException( "Illegal standard square notation" );
		
		char colNotation=notation.charAt(0);
		char rowNotation=notation.charAt(1);
		
		byte row = getStandardRowFromNotation( rowNotation );
		byte col = getStandardColFromNotation( colNotation );
		
		return ( new Square(row, col) );
	}
	
	private static byte getStandardRowFromNotation( final char rowNotation )
	{
		if ( rowNotation>='1' && rowNotation<='8' )
			return ((byte) (7-(rowNotation-'1')));
		else
			throw new RuntimeException( "Illegal standard row notation" );
	}
	
	private static byte getStandardColFromNotation( char colNotation )
	{
		colNotation=Character.toLowerCase( colNotation );
		if ( colNotation>='a' && colNotation<='h' )
			return ((byte) (colNotation-'a'));
		else
			throw new RuntimeException( "Illegal standard col notation" );
	}
}
