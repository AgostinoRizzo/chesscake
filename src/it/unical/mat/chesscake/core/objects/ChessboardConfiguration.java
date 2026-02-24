/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

/**
 * @author Agostino
 *
 */
public class ChessboardConfiguration
{
	private char[][] hashEncoding=null;
	private Move originatorMove=null;
	private Piece capturedPiece=null;
	
	public ChessboardConfiguration( final Chessboard< ChessboardItem > chessboard, final Move originatorMove )
	{
		this.hashEncoding=chessboard.getHashEncoding();
		this.originatorMove=originatorMove;// new Move( originatorMove );
	}
	
	public ChessboardConfiguration( final Chessboard< ChessboardItem > chessboard, final Move originatorMove, final Piece capturedPiece )
	{
		this.hashEncoding=chessboard.getHashEncoding();
		this.originatorMove=originatorMove;// new Move( originatorMove );
		this.capturedPiece=capturedPiece;
	}
	
	public char[][] getHashEncoding()
	{
		return hashEncoding;
	}
	
	public Move getOriginatorMove()
	{
		return originatorMove;
	}
	
	public void setOriginatorMove(Move originatorMove)
	{
		this.originatorMove = originatorMove;
	}
	
	public Piece getCapturedPiece()
	{
		return capturedPiece;
	}
	
	public void setCapturedPiece(Piece capturedPiece)
	{
		this.capturedPiece = capturedPiece;
	}
	
	public StandardChessboard getChessboard()
	{
		StandardChessboard chessboard=new StandardChessboard();
		
		int c;
		for( int r=0; r<hashEncoding.length; ++r )
			for( c=0; c<hashEncoding[r].length; ++c )
				chessboard.setItem( new Square(r, c), getItemFromEncoding(hashEncoding[r][c], r, c, chessboard) );
		
		return chessboard;
	}	
	
	private ChessboardItem getItemFromEncoding( final char encoding, final int r, final int c, final Chessboard< ChessboardItem > chessboard )
	{
		final Square location=new Square(r, c);
		
		if ( encoding==' ' )
			return new EmptyTile( location );
		
		final PiecesColor color= (Character.isLowerCase(encoding)) ? PiecesColor.WHITE : PiecesColor.BLACK;
		
		switch (Character.toLowerCase(encoding))
		{
		case 'p': return new Pawn(color, chessboard);
		case 'n': return new Knight(color, chessboard);
		case 'b': return new Bishop(color, chessboard);
		case 'r': return new Rook(color, chessboard);
		case 'q': return new Queen(color, chessboard);
		case 'k': return new King(color, chessboard);
		}
		
		return null;
	}
}
