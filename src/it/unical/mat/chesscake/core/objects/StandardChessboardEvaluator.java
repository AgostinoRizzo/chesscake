/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public class StandardChessboardEvaluator implements ChessboardEvaluator
{
	private StandardChessboard chessboard=null;
	private PiecesColor color=null;
	
	public StandardChessboardEvaluator( StandardChessboard chessboard,
										PiecesColor        color )
	{
		this.chessboard=chessboard;
		this.color=color;
	}
	
	@Override
	public boolean kingInCheck()
	{
		final King king=chessboard.getKing(color);
		if ( king==null )
			return false;
		
		final PiecesColor enemyColor=PiecesColor.getOppositeColor(color);
		
		for( ChessboardItem item : chessboard )
			if ( item instanceof Piece )
			{
				Piece p=(Piece) item;
				if ( p.getColor()==enemyColor && p.legalMove(king.getLocation())!=null )
					return true;
			}
		return false;
	}

	@Override
	public boolean finalState()
	{
		return ( chessboard.allLegalMoves(PiecesColor.WHITE).isEmpty() ||
				 chessboard.allLegalMoves(PiecesColor.BLACK).isEmpty() );
	}

	@Override
	public boolean checkMate()
	{
		return chessboard.allLegalMoves(color).isEmpty();
	}
	
}
