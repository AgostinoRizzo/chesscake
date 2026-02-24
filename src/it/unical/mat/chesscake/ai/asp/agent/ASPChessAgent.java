/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.agent;

import java.util.Stack;

import it.unical.mat.chesscake.ai.asp.lang.ASPConfig;
import it.unical.mat.chesscake.ai.asp.lang.LevelWeightStack;
import it.unical.mat.chesscake.ai.asp.lang.Solution;
import it.unical.mat.chesscake.ai.asp.provider.OpeningASPProvider;
import it.unical.mat.chesscake.core.gameplay.Match;
import it.unical.mat.chesscake.core.gameplay.Play;
import it.unical.mat.chesscake.core.objects.Chessboard;
import it.unical.mat.chesscake.core.objects.ChessboardItem;
import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.Piece;
import it.unical.mat.chesscake.core.objects.PieceType;
import it.unical.mat.chesscake.core.objects.PiecesColor;

/**
 * @author Agostino
 *
 */
public abstract class ASPChessAgent implements Runnable
{
	public static final int LOOK_AHEAD_DEPTH = 2;
	
	protected Chessboard< ChessboardItem > chessboard=null;
	protected PiecesColor color;
	protected Stack< Play > history=null;
	protected AgentCallback callback=null;
	
	protected double attackDefenseFactor=1.0f;
	protected double tacticFactor=1.0f;
	protected double strategyFactor=1.0f;
	
	private float totalTime=0.0f;
	
	private int num_evalutations=0;
	
	public ASPChessAgent( Chessboard< ChessboardItem > chessboard,
						  PiecesColor color )
	{
		this.chessboard=chessboard;
		this.color=color;
	}
	
	public void setPiecesColor( PiecesColor color )
	{
		this.color = color;
	}
	
	public void setHistory( Stack< Play > history )
	{
		this.history = history;
	}
	
	public void setCallback( AgentCallback callback )
	{
		this.callback = callback;
	}
	
	public void solve( AgentCallback callback )
	{
		this.callback=callback;
		new Thread( this ).start();
	}
	
	@Override
	public void run()
	{
		if ( callback!=null )
		{
			callback.aquireLock();
			Move bestMove=solve();
			callback.releaseLock();
			callback.onAgentPlay(bestMove);
		}
		else
		{
			Move bestMove=solve();
			callback.onAgentPlay(bestMove);
		}	
	}
	
	public void printStats()
	{
		System.out.println( "Total time: "+totalTime+" sec");
		System.out.println( "Num evaluations: "+ num_evalutations );
	}
	
	public void setAttackDefenseFactor(double attackDefenseFactor)
	{
		this.attackDefenseFactor = attackDefenseFactor;
	}
	public void setTacticFactor(double tacticFactor)
	{
		this.tacticFactor = tacticFactor;
	}
	public void setStrategyFactor(double strategyFactor)
	{
		this.strategyFactor = strategyFactor;
	}
	
	public Move solve()
	{
		final long startTime=System.currentTimeMillis();
		
		try
		{
			return solve( LOOK_AHEAD_DEPTH );
		} 
		finally
		{
			final long endTime=System.currentTimeMillis();
			totalTime=(endTime-startTime)/1000.0f;
			//printStats();
		}
	}
	
	protected Move solve( final int lookAheadDepth )
	{
		Match.getInstance().getReasoningStatements().clear();
		
		final Move openingMove = getOpeningMove(history);
		if ( openingMove!=null )
			return openingMove;
		
		Solution sol=new Solution();
		lookAhead( lookAheadDepth, LevelWeightStack.MIN_STACK, LevelWeightStack.MAX_STACK, color, true, false, sol );
		
		return sol.getMove();
	}
	
	protected Move getOpeningMove( final Stack< Play > history )
	{
		OpeningASPProvider openingProvider=new OpeningASPProvider( history );
		openingProvider.solve();
		
		Match.getInstance().getReasoningStatements().addAll( openingProvider.getReasoningStatements() );
		
		return openingProvider.getSolution();
	}
	
	protected abstract LevelWeightStack lookAhead( final int depth, LevelWeightStack a, LevelWeightStack b, final PiecesColor turnColor, final boolean greedyEvaluationFilter, final boolean logicalEvaluation, Solution sol );
	
	protected Play applyMove( final Move m, final PiecesColor turnColor )
	{
		return new Play(m, chessboard.apply(m), turnColor);
	}
	
	protected void undoMove( final Play play )
	{
		Move undoMove=play.getMove();
		undoMove.reverse();
		undoMove.apply(chessboard);
		undoMove.reverse();
		final Piece eatenPiece=play.getEatenPiece();
		if ( eatenPiece!=null )
			chessboard.setItem( undoMove.getTo(), eatenPiece );
	}
	
	protected void updateSolution( Solution                  sol, 
								   final Move                currMove, 
								   final LevelWeightStack    currValue )
	{
		if ( sol!=null && ( sol.getValue()==null || !sol.getValue().equals( currValue ) ) )
		{
			sol.setMove( new Move(currMove) );
			sol.setValue(currValue);
		}
	}
	
	protected LevelWeightStack evaluateConfiguration( final Chessboard< ChessboardItem > conf )
	{
		LevelWeightStack value=new LevelWeightStack( LevelWeightStack.MIN_STACK );
		
		int myMaterial=0;
		int enemyMaterial=0;
		
		int myPosPlacementBonus=0;
		int myNegPlacementBonus=0;
		int bonus;
		
		for ( ChessboardItem item : conf )
			if ( item instanceof Piece )
			{
				Piece p=(Piece) item;
				if ( p.getColor()==color )
				{
					if ( p.getType()!=PieceType.KING )
						myMaterial+=p.getScore();
					
					bonus=p.getPlacementBonus();
					if ( bonus>=0 )
						myPosPlacementBonus+=bonus;
					else
						myNegPlacementBonus+=(-bonus);
				}
				else
				{
					if ( p.getType()!=PieceType.KING )
						enemyMaterial+=p.getScore();
					
					bonus=p.getPlacementBonus();
					if ( bonus>=0 )
					{
					} else
					{
					}
				}
			}
		
		
		final int MAT_DEF=0;
		final int MAT_ATT=1;
		final int MY_PLAC=2;
		final int EN_PLAC=3;
		
		int[] weights=new int[4];
		weights[MAT_DEF]= ( myMaterial<enemyMaterial ) ? (enemyMaterial-myMaterial) : 0;
		weights[MAT_ATT]= ( myMaterial>=enemyMaterial ) ? 40-(myMaterial-enemyMaterial) : 0;
		
		weights[MY_PLAC]=  myNegPlacementBonus;
		weights[EN_PLAC]=  myPosPlacementBonus;
		
		value.put( ASPConfig.DEFENSE_LEVEL, weights[MAT_DEF]  );
		value.put( ASPConfig.ATTACK_LEVEL, weights[MAT_ATT]  );
		value.put( ASPConfig.MY_STRATEGY_LEVEL, weights[MY_PLAC]  );
		value.put( ASPConfig.ENEMY_STRATEGY_LEVEL, weights[EN_PLAC]  );
		
		if ( chessboard.getEvaluator(color).checkMate() )
			value=LevelWeightStack.MAX_STACK;
		return value;
	}
	
	protected boolean isOnRoot( final int depth )
	{
		return ( depth==LOOK_AHEAD_DEPTH );
	}
	 
}
