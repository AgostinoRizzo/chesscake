/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public class Move implements Cloneable
{
	private Square from=null;
	private Square to=null;
	
	public Move( Square from, Square to )
	{
		this.from=from;
		this.to=to;
	}
	
	public Move( final Move m )
	{
		if (m!=null )
		{
			from=new Square(m.from);
			to=new Square(m.to);
		}
	}
	
	public Square getFrom()
	{
		return from;
	}
	
	public Square getTo()
	{
		return to;
	}
	
	public boolean stuck()
	{
		return from.equals(to);
	}
	
	public Piece apply( Chessboard< ChessboardItem > chessboard )
	{
		ChessboardItem toItem=chessboard.getItem(to);
		Piece eatenPiece= (toItem instanceof Piece ) ? ((Piece) toItem) : null;
		
		chessboard.setItem( to, chessboard.getItem(from) );
		chessboard.setItem( from, new EmptyTile() );
		chessboard.getItem( to ).setLocation( to );
		
		return eatenPiece;
	}
	
	public void reverse()
	{
		final Square tmp=from;
		from=to;
		to=tmp;
	}
	
	@Override
	public String toString()
	{
		return from.toString()+":"+to.toString();
	}
	
	@Override
	public Move clone() throws CloneNotSupportedException
	{
		return new Move(this);
	}
	
	@Override
	public boolean equals( Object obj )
	{
		if ( obj instanceof Move )
		{
			Move other=(Move) obj;
			return ( this.from.equals(other.from) && this.to.equals(other.to) );
		}
		return false;
	}
	
	public static Move parseMove( final String in )
	{
		// "1, 2, 3, 4"
		int r, c;
		int i=0, j=0;
		
		j=in.indexOf(',', i);
		r=Integer.parseInt( in.substring(i, j).trim() );
		i=j+1;
		j=in.indexOf(',', i);
		c=Integer.parseInt( in.substring(i, j).trim() );
		Square from=new Square(r, c);
		
		i=j+1;
		j=in.indexOf(',', i);
		r=Integer.parseInt( in.substring(i, j).trim() );
		i=j+1;
		c=Integer.parseInt( in.substring(i).trim() );
		Square to=new Square(r, c);
		
		return new Move( from, to );
	}
}
