/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public interface ChessboardEvaluator
{
	public boolean kingInCheck();
	public boolean finalState();
	public boolean checkMate();
}
