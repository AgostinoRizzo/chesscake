/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public interface ChessboardItem 
{
	public Square getLocation();
	public void   setLocation( final Square location );
	
	public char getHashEncoding();
}
