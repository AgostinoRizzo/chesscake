/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public class EmptyTile implements ChessboardItem
{
	private Square location=null;
	
	public EmptyTile() 
	{ this.location = new Square(); }
	
	public EmptyTile( final byte row, final byte col )
	{ this.location=new Square( row, col ); }
	
	public EmptyTile( final Square location )
	{ this.location=location.clone(); }
	
	@Override
	public Square getLocation() 
	{ return location.clone(); }

	@Override
	public void setLocation( final Square location ) 
	{ this.location=location.clone(); }

	@Override
	public char getHashEncoding()
	{
		return ' ';
	}

}
