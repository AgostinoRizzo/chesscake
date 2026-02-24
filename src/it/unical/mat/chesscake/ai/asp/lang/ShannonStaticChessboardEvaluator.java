package it.unical.mat.chesscake.ai.asp.lang;

import it.unical.mat.chesscake.core.objects.Chessboard;
import it.unical.mat.chesscake.core.objects.ChessboardItem;
import it.unical.mat.chesscake.core.objects.Piece;
import it.unical.mat.chesscake.core.objects.PieceType;
import it.unical.mat.chesscake.core.objects.PiecesColor;

public class ShannonStaticChessboardEvaluator extends StaticChessboardEvaluator
{

	public ShannonStaticChessboardEvaluator(Chessboard<ChessboardItem> chessboard, PiecesColor color)
	{
		super(chessboard, color);
	}
	
	@Override
	public EvaluationValue evaluate()
	{
		EvaluationValue ans=new EvaluationValue();
		
		if ( chessboard.getEvaluator(PiecesColor.getOppositeColor(color)).checkMate() )
			return EvaluationValue.MAX;
		if ( chessboard.getEvaluator(color).checkMate() )
			return EvaluationValue.MIN;
		
		int value=0;
		
		value+=getMaterialScore();
		value+=getMobilityScore()*0.1f;
		value+=getPlacementsScore()*0.01f;
		
		ans.setValue(value);
		
		return ans;
	}

	@Override
	protected int getMaterialScore()
	{
		int ans=0;
		int currScore;
		Piece p;
		for ( ChessboardItem item : chessboard )
			if ( item instanceof Piece )
			{
				p=(Piece) item;
				currScore=getPieceTypeMaterial(p.getType());
				ans+= (p.getColor()==color) ? currScore : -currScore;
			}
		return ans;
	}
	
	protected int getMobilityScore()
	{
		return chessboard.allLegalMoves(color).size()-
				chessboard.allLegalMoves(PiecesColor.getOppositeColor(color)).size();
	}
	
	protected int getPlacementsScore()
	{
		int ans=0;
		int currScore;
		Piece p;
		for ( ChessboardItem item : chessboard )
			if ( item instanceof Piece )
			{
				p=(Piece) item;
				currScore=p.getPlacementBonus();
				ans+= (p.getColor()==color) ? currScore : -currScore;
			}
		return ans;
	}
	
	@Override
	protected int getPieceTypeMaterial(PieceType type)
	{
		switch (type)
		{
		case PAWN:   return 1;
		case KNIGHT: return 3;
		case BISHOP: return 3;
		case ROOK:   return 5;
		case QUEEN:  return 10;
		case KING:   return 200;
		default:     return 1;
		}
	}
}
