/**
 * 
 */
package it.unical.mat.chesscake.gui.application;

import it.unical.mat.chesscake.core.objects.PiecesColor;
import it.unical.mat.chesscake.gui.graphics.Hightlight;
import it.unical.mat.chesscake.core.objects.Piece;
import javafx.scene.image.Image;

/**
 * @author Agostino
 *
 */
public class Resources
{
	public static final String MAIN_WINDOW_NAME = "MainWindow.fxml";
	public static final String MATCH_CONFIG_WINDOW_NAME = "MatchConfigWindow.fxml";
	
	public static final String CHESSBOARD_DRAWABLE_PATH   = "file:res/drawable/chessboard.png";
	
	public static final String WHITE_PAWN_DRAWABLE_PATH   = "file:res/drawable/white_pawn.png";
	public static final String WHITE_KNIGHT_DRAWABLE_PATH = "file:res/drawable/white_knight.png";
	public static final String WHITE_BISHOP_DRAWABLE_PATH = "file:res/drawable/white_bishop.png";
	public static final String WHITE_ROOK_DRAWABLE_PATH   = "file:res/drawable/white_rook.png";
	public static final String WHITE_QUEEN_DRAWABLE_PATH  = "file:res/drawable/white_queen.png";
	public static final String WHITE_KING_DRAWABLE_PATH   = "file:res/drawable/white_king.png";
	
	public static final String BLACK_PAWN_DRAWABLE_PATH   = "file:res/drawable/black_pawn.png";
	public static final String BLACK_KNIGHT_DRAWABLE_PATH = "file:res/drawable/black_knight.png";
	public static final String BLACK_BISHOP_DRAWABLE_PATH = "file:res/drawable/black_bishop.png";
	public static final String BLACK_ROOK_DRAWABLE_PATH   = "file:res/drawable/black_rook.png";
	public static final String BLACK_QUEEN_DRAWABLE_PATH  = "file:res/drawable/black_queen.png";
	public static final String BLACK_KING_DRAWABLE_PATH   = "file:res/drawable/black_king.png";
	
	public static final String YELLOW_HIGHLIGHT_DRAWABLE_PATH   = "file:res/drawable/yellow_highlight.png";
	public static final String GREEN_HIGHLIGHT_DRAWABLE_PATH    = "file:res/drawable/green_highlight.png";
	public static final String RED_HIGHLIGHT_DRAWABLE_PATH      = "file:res/drawable/red_highlight.png";
	public static final String PURPLE_HIGHLIGHT_DRAWABLE_PATH   = "file:res/drawable/purple_highlight.png";
	
	public static Image CHESSBOARD_DRAWABLE   = null;
	
	public static Image WHITE_PAWN_DRAWABLE   = null;
	public static Image WHITE_KNIGHT_DRAWABLE = null;
	public static Image WHITE_BISHOP_DRAWABLE = null;
	public static Image WHITE_ROOK_DRAWABLE   = null;
	public static Image WHITE_QUEEN_DRAWABLE  = null;
	public static Image WHITE_KING_DRAWABLE   = null;
	
	public static Image BLACK_PAWN_DRAWABLE   = null;
	public static Image BLACK_KNIGHT_DRAWABLE = null;
	public static Image BLACK_BISHOP_DRAWABLE = null;
	public static Image BLACK_ROOK_DRAWABLE   = null;
	public static Image BLACK_QUEEN_DRAWABLE  = null;
	public static Image BLACK_KING_DRAWABLE   = null;
	
	public static Image YELLOW_HIGHLIGHT_DRAWABLE = null;
	public static Image GREEN_HIGHLIGHT_DRAWABLE  = null;
	public static Image RED_HIGHLIGHT_DRAWABLE    = null;
	public static Image PURPLE_HIGHLIGHT_DRAWABLE = null;
	
	public static void load()
	{
		CHESSBOARD_DRAWABLE = new Image( CHESSBOARD_DRAWABLE_PATH );
		
		WHITE_PAWN_DRAWABLE   = new Image( WHITE_PAWN_DRAWABLE_PATH );
		WHITE_KNIGHT_DRAWABLE = new Image( WHITE_KNIGHT_DRAWABLE_PATH );
		WHITE_BISHOP_DRAWABLE = new Image( WHITE_BISHOP_DRAWABLE_PATH );
		WHITE_ROOK_DRAWABLE   = new Image( WHITE_ROOK_DRAWABLE_PATH );
		WHITE_QUEEN_DRAWABLE  = new Image( WHITE_QUEEN_DRAWABLE_PATH );
		WHITE_KING_DRAWABLE   = new Image( WHITE_KING_DRAWABLE_PATH );
		
		BLACK_PAWN_DRAWABLE   = new Image( BLACK_PAWN_DRAWABLE_PATH );
		BLACK_KNIGHT_DRAWABLE = new Image( BLACK_KNIGHT_DRAWABLE_PATH );
		BLACK_BISHOP_DRAWABLE = new Image( BLACK_BISHOP_DRAWABLE_PATH );
		BLACK_ROOK_DRAWABLE   = new Image( BLACK_ROOK_DRAWABLE_PATH );
		BLACK_QUEEN_DRAWABLE  = new Image( BLACK_QUEEN_DRAWABLE_PATH );
		BLACK_KING_DRAWABLE   = new Image( BLACK_KING_DRAWABLE_PATH );
		
		YELLOW_HIGHLIGHT_DRAWABLE = new Image( YELLOW_HIGHLIGHT_DRAWABLE_PATH );
		GREEN_HIGHLIGHT_DRAWABLE  = new Image( GREEN_HIGHLIGHT_DRAWABLE_PATH );
		RED_HIGHLIGHT_DRAWABLE    = new Image( RED_HIGHLIGHT_DRAWABLE_PATH );
		PURPLE_HIGHLIGHT_DRAWABLE = new Image( PURPLE_HIGHLIGHT_DRAWABLE_PATH );
	}
	
	public static Image getPieceDrawable( final Piece p )
	{
		if ( p.getColor()==PiecesColor.WHITE )
		{
			switch ( p.getType() )
			{
			case PAWN   : return WHITE_PAWN_DRAWABLE;
			case KNIGHT : return WHITE_KNIGHT_DRAWABLE;
			case BISHOP : return WHITE_BISHOP_DRAWABLE;
			case ROOK   : return WHITE_ROOK_DRAWABLE;
			case QUEEN  : return WHITE_QUEEN_DRAWABLE;
			case KING   : return WHITE_KING_DRAWABLE;
			}
		}
		else
		{
			switch ( p.getType() )
			{
			case PAWN   : return BLACK_PAWN_DRAWABLE;
			case KNIGHT : return BLACK_KNIGHT_DRAWABLE;
			case BISHOP : return BLACK_BISHOP_DRAWABLE;
			case ROOK   : return BLACK_ROOK_DRAWABLE;
			case QUEEN  : return BLACK_QUEEN_DRAWABLE;
			case KING   : return BLACK_KING_DRAWABLE;
			}
		}
		
		return null;
	}
	
	public static Image getHighlightDrawable( final Hightlight h )
	{
		switch ( h )
		{	
		case YELLOW : return YELLOW_HIGHLIGHT_DRAWABLE;
		case GREEN  : return GREEN_HIGHLIGHT_DRAWABLE;
		case RED    : return RED_HIGHLIGHT_DRAWABLE;
		case PURPLE : return PURPLE_HIGHLIGHT_DRAWABLE;
		default     : return null;
		}
	}
}
