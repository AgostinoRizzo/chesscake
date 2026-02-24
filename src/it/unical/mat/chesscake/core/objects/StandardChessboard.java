/**
 * 
 */
package it.unical.mat.chesscake.core.objects;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @author Agostino
 *
 */
public class StandardChessboard implements Chessboard<ChessboardItem>
{
	private static final byte SIZE = 8;
	private ChessboardItem[][] board=null;
	
	public StandardChessboard() 
	{
		board = new ChessboardItem[SIZE][SIZE];
		byte j;
		for( byte i=0; i<SIZE; ++i )
			for( j=0; j<SIZE; ++j )
				board[i][j]=new EmptyTile( i, j );
	}
	
	@Override
	public int getSize() 
	{ return SIZE; }

	@Override
	public ChessboardItem getItem( final Square from )
	{
		assertIntoClassicChessboardLimits( from );
		return board[from.getRow()][from.getCol()];
	}

	@Override
	public void setItem( final Square to, ChessboardItem item)
	{
		assertIntoClassicChessboardLimits( to );
		item.setLocation( to );
		board[to.getRow()][to.getCol()]=item;
		
	}
	
	@Override
	public void clear()
	{
		byte j;
		for( byte i=0; i<SIZE; ++i )
			for( j=0; j<SIZE; ++j )
			{
				if ( board[i][j] instanceof Piece )
					((Piece) board[i][j]).takeOut();
				board[i][j]=new EmptyTile( i, j );
			}
	}
	
	@Override
	public void setup() 
	{
		clear();
		
		byte   col;
		Square location=null;
		Piece  tmpPiece=null;
		
		final PieceType[] FIRST_LAST_ROW_TYPES = 
			{ PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN, 
			  PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK };
		
		for( col=0; col<SIZE; ++col )
		{
			/* *** first and last row pieces setup *** */
			
			/* first black row setup */
			location = new Square( (byte) 0, col );
			tmpPiece = Piece.create( PiecesColor.BLACK, FIRST_LAST_ROW_TYPES[col], this );
			tmpPiece.setLocation( location );
			board[0][col] = tmpPiece;
			
			/* last white row setup */
			location = new Square( (byte) 7, col );
			tmpPiece = Piece.create( PiecesColor.WHITE, FIRST_LAST_ROW_TYPES[col], this );
			tmpPiece.setLocation( location );
			board[7][col] = tmpPiece;
			
			/* *** PAWNs setup *** */
			
			/* black row pawns */
			location        = new Square( (byte) 1, col );
			board[1][col]   = new Pawn(PiecesColor.BLACK, location, this);
			
			/* white row pawns */
			location      = new Square( (byte) 6, col );
			board[6][col] = new Pawn(PiecesColor.WHITE, location, this);
		}
	}
	
	@Override
	public List<Move> allLegalMoves( final PiecesColor color )
	{
		List< Move > allMoves=new ArrayList<>();
		
		for( ChessboardItem item : this )
			if ( item instanceof Piece )
			{
				Piece p=(Piece) item;
				if ( p.getColor()==color )
					allMoves.addAll( p.allLegalMoves() );
			}
		
		return allMoves;
	}
	
	@Override
	public Piece apply( final Move m )
	{
		if ( m.stuck() )
			return null;
		
		return m.apply( this );
	}
	
	@Override
	public Iterator<ChessboardItem> iterator()
	{
		return new ChessboardIterator( this, 0, 0 );
	}
	
	@Override
	public ChessboardEvaluator getEvaluator(PiecesColor color)
	{
		return new StandardChessboardEvaluator( this, color );
	}
	
	@Override
	public char[][] getHashEncoding()
	{
		char[][] hashEncoding=new char[SIZE][SIZE];
		
		int c;
		for( int r=0; r<SIZE; ++r )
			for( c=0; c<SIZE; ++c )
				hashEncoding[r][c]=board[r][c].getHashEncoding();
		
		return hashEncoding;
	}
	
	public King getKing( final PiecesColor color )
	{
		for( ChessboardItem item : this )
			if ( item instanceof King )
			{
				King k=(King) item;
				if ( k.getColor()==color )
					return k;
			}
		return null;
	}
	
	static boolean isInClassicChessboardLimits( final Square s )
	{ 
		final int row=s.getRow();
		final int col=s.getCol();
		return ( row>=0 && row<SIZE && col>=0 && col<SIZE ); 
	}
	
	static void assertIntoClassicChessboardLimits( final Square s )
	{
		if ( !isInClassicChessboardLimits( s ) )
			throw new RuntimeException( "Input square must be in classic chessboard limits" );
	}

}
