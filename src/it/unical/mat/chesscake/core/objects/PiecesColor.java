/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public enum PiecesColor 
{
	WHITE, BLACK;
	
	@Override
	public String toString()
	{
		return ( this==PiecesColor.WHITE ) ? "WHITE" : "BLACK";
	}
	
	public static PiecesColor getOppositeColor( final PiecesColor c )
	{
		if ( c==WHITE )
			return BLACK;
		return WHITE;
	}
}
