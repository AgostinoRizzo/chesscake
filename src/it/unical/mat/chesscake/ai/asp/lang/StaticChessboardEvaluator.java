/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.lang;

import it.unical.mat.chesscake.core.objects.Chessboard;
import it.unical.mat.chesscake.core.objects.ChessboardConfiguration;
import it.unical.mat.chesscake.core.objects.ChessboardItem;
import it.unical.mat.chesscake.core.objects.Piece;
import it.unical.mat.chesscake.core.objects.PieceType;
import it.unical.mat.chesscake.core.objects.PiecesColor;

/**
 * @author Agostino
 *
 */
public class StaticChessboardEvaluator
{
	public static final int MATERIAL_SCORE_FACTOR    = 1;
	public static final int PLACEMENT_SCORE_FACTOR   = 1;
	public static final int BISHOP_PAIR_SCORE_FACTOR = 1;
	
	protected Chessboard< ChessboardItem > chessboard=null;
	protected PiecesColor color=null;
	
	public StaticChessboardEvaluator( final Chessboard< ChessboardItem > chessboard, final PiecesColor color )
	{
		this.chessboard=chessboard;
		this.color=color;
	}
	static int n=0;
	public EvaluationValue evaluate()
	{
		EvaluationValue ans=new EvaluationValue();
		
		if ( chessboard.getEvaluator(PiecesColor.getOppositeColor(color)).checkMate() )
			return EvaluationValue.MAX;
		if ( chessboard.getEvaluator(color).checkMate() )
			return EvaluationValue.MIN;
		
		/*StaticEvaluationProvider evaluationProvider=
				new StaticEvaluationProvider(new ChessboardConfiguration( chessboard, null ), color );
		evaluationProvider.solve();
		++n; System.out.println("N: "+n);
		ASPEvaluationFact evaluationFact=evaluationProvider.getEvaluationFact();*/
		
		int value=0;
		
		value+=getMaterialScore()*MATERIAL_SCORE_FACTOR;
		//value+=getPlacementScore()*PLACEMENT_SCORE_FACTOR;
		//value+=getBishopPairScore(evaluationFact)*BISHOP_PAIR_SCORE_FACTOR;
		
		ans.setValue(value);
		
		return ans;
	}
	
	public EvaluationValue evaluatePositionalConfig()
	{
		EvaluationValue ans=new EvaluationValue();
		
		if ( chessboard.getEvaluator(PiecesColor.getOppositeColor(color)).checkMate() )
			return EvaluationValue.MAX;
		if ( chessboard.getEvaluator(color).checkMate() )
			return EvaluationValue.MIN;
		
		/*StaticEvaluationProvider evaluationProvider=
				new StaticEvaluationProvider(new ChessboardConfiguration( chessboard, null ), color );
		evaluationProvider.solve();
		++n; System.out.println("N: "+n);
		ASPEvaluationFact evaluationFact=evaluationProvider.getEvaluationFact();*/
		
		int value=0;
		
		//value+=getMaterialScore()*MATERIAL_SCORE_FACTOR;
		value+=getPlacementScore()*PLACEMENT_SCORE_FACTOR;
		//value+=getBishopPairScore(evaluationFact)*BISHOP_PAIR_SCORE_FACTOR;
		
		ans.setValue(value);
		
		return ans;
	}
	
	protected int getMaterialScore()
	{
		int ans=0;
		int currScore;
		Piece p;
		for ( ChessboardItem item : chessboard )
			if ( item instanceof Piece )
			{
				p=(Piece) item;
				if ( p.getType()!=PieceType.KING )
				{
					currScore=getPieceTypeMaterial(p.getType());
					ans+= (p.getColor()==color) ? currScore : -currScore;
				}
			}
		return ans;
	}
	
	private int getPlacementScore()
	{
		int ans=0;
		int currScore;
		Piece p;
		for ( ChessboardItem item : chessboard )
			if ( item instanceof Piece )
			{
				p=(Piece) item;
				currScore=p.getPlacementBonus()*50;
				ans+= (p.getColor()==color) ? currScore : -currScore;
			}
		return ans;
	}
	
	private int getBishopPairScore( final EvaluationFeatures evaluationFeatures )
	{
		int ans=0;
		ans+= ( evaluationFeatures.getMyBishopPair()>=2 )    ?  1438/16 : 0;
		ans+= ( evaluationFeatures.getEnemyBishopPair()>=2 ) ? -1438/16 : 0;
		return ans;
	}
	
	protected int getPieceTypeMaterial( final PieceType type )
	{
		switch (type)
		{
		case PAWN:   return 136;
		case KNIGHT: return 782;
		case BISHOP: return 830;
		case ROOK:   return 1289;
		case QUEEN:  return 2530;
		case KING:   return 1000000;
		default:     return 136;
		}
	}
}
