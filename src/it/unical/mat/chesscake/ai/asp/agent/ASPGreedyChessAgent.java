/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.agent;

import java.util.ArrayList;
import java.util.List;

import it.unical.mat.chesscake.ai.asp.lang.EvaluationValue;
import it.unical.mat.chesscake.ai.asp.lang.LevelWeightStack;
import it.unical.mat.chesscake.ai.asp.lang.LookAheadSolution;
import it.unical.mat.chesscake.ai.asp.lang.ShannonStaticChessboardEvaluator;
import it.unical.mat.chesscake.ai.asp.lang.Solution;
import it.unical.mat.chesscake.ai.asp.lang.StaticChessboardEvaluator;
import it.unical.mat.chesscake.ai.asp.provider.BestGreedyMovesProvider;
import it.unical.mat.chesscake.ai.asp.provider.DeepSerachReductionProvider;
import it.unical.mat.chesscake.ai.asp.search.CheckmateSearch;
import it.unical.mat.chesscake.ai.asp.search.MatchDeepSearch;
import it.unical.mat.chesscake.ai.asp.search.OptimizedMatchDeepSearch;
import it.unical.mat.chesscake.ai.asp.search.SearchConfigs;
import it.unical.mat.chesscake.core.gameplay.Play;
import it.unical.mat.chesscake.core.objects.Chessboard;
import it.unical.mat.chesscake.core.objects.ChessboardConfiguration;
import it.unical.mat.chesscake.core.objects.ChessboardItem;
import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.PiecesColor;

/**
 * @author Agostino
 *
 */
public class ASPGreedyChessAgent extends ASPChessAgent
{
	public ASPGreedyChessAgent( Chessboard<ChessboardItem> chessboard, 
								PiecesColor color )
	{
		super(chessboard, color);
	}

	private int staticEvaluationCount=0;
	private int staticLogicalEvaluationCount=0;
	
	protected EvaluationValue lookAhead( int depth, EvaluationValue a, EvaluationValue b, PiecesColor turnColor,
							             boolean greedyEvaluationFilter, boolean logicalEvaluation, LookAheadSolution sol )
	{
		/* look ahead for "safe" moves. */
		LookAheadSolution safeMovesSol=new LookAheadSolution();
		
		if ( SearchConfigs.FIND_SAFE_MOVES )
		{
			safeMovesSol.getValue().toMin();
			staticEvaluationCount=0;
			CheckmateSearch checkmateSearch=new CheckmateSearch( Integer.MAX_VALUE, PiecesColor.WHITE );
			
			EvaluationValue ans= lookAheadForSafeMoves( SearchConfigs.SAFE_MOVES_SEARCH_DEPTH, 0, EvaluationValue.MIN, EvaluationValue.MAX, color, safeMovesSol, checkmateSearch );
			
			SearchConfigs.SAFE_MOVES_STATIC_EVALUATIONS=Integer.toString(staticEvaluationCount);
			SearchConfigs.SAFE_MOVES_COUNT=Integer.toString(safeMovesSol.getMoves().size());
			SearchConfigs.SAFE_MOVES_REACHABLE_SCORE=SearchConfigs.getScoreLabel(ans.getValue())+" in "+ans.getDepth()+" moves";
			
			if ( checkmateSearch.getDepth()<Integer.MAX_VALUE )
			{
				SearchConfigs.SAFE_MOVES_CHECKMATE="("+checkmateSearch.getSubjectColor().toString()+") in "+checkmateSearch.getDepth()+" moves";
			}
			else
				SearchConfigs.SAFE_MOVES_CHECKMATE="---";
		}
		else
		{
			safeMovesSol.getMoves().clear();
			safeMovesSol.getMoves().addAll( chessboard.allLegalMoves(color) );
		}
		
		sol.getMoves().clear();
		if ( safeMovesSol.getMoves().size()>=1 ) // TODO: >1
		{
			MatchDeepSearch matchDeepSearch= (SearchConfigs.OPTIMIZED_MATCH_DEEP_SEARCH)
											 ? new OptimizedMatchDeepSearch(chessboard, color, safeMovesSol.getMoves())
											 : new MatchDeepSearch(chessboard, color, safeMovesSol.getMoves());
			sol.getMoves().add( (Move) matchDeepSearch.search() );
		}
		else
			sol.getMoves().add(safeMovesSol.getMoves().get(0));
		
		return EvaluationValue.MIN;
	}
	
	@Override
	protected LevelWeightStack lookAhead( int depth, LevelWeightStack a, LevelWeightStack b, PiecesColor turnColor,
										  boolean greedyEvaluationFilter, boolean logicalEvaluation, Solution sol )
	{
		LookAheadSolution laSol=new LookAheadSolution();
		laSol.getValue().toMin();
		lookAhead( depth, EvaluationValue.MIN, EvaluationValue.MAX, turnColor, false, false, laSol );
		sol.setMove(laSol.getMoves().get(0));
		//printStatistics();
		
		return LevelWeightStack.NULL_STACK;
	}
	
	protected ChessboardConfiguration lookAhead( final int depth, Move originatorMove, final PiecesColor turnColor, final List< ChessboardConfiguration > reachableConfigs, final List< Move > safeMoves )
	{
		if ( depth<=0 || chessboard.getEvaluator(turnColor).finalState() )
		{
			reachableConfigs.add( new ChessboardConfiguration(chessboard, originatorMove) );
			return null;
		}
		
		List< Move > allLegalMoves= (safeMoves==null) ? chessboard.allLegalMoves( turnColor ) : safeMoves;
		Play play=null;
		ChessboardConfiguration configToEvaluate=null;
		
		BestGreedyMovesProvider bestGreedyMovesProvider=new BestGreedyMovesProvider(turnColor);
		final boolean nullOriginatorMove= (originatorMove==null);
		
		for( Move m : allLegalMoves )
		{			
			play=applyMove( m, turnColor );
			
			if ( nullOriginatorMove )
				originatorMove=m;
			
			configToEvaluate=new ChessboardConfiguration(chessboard, originatorMove);
			bestGreedyMovesProvider.addChessboardConfiguration(configToEvaluate, m);
			
			undoMove( play );
		}
		
		bestGreedyMovesProvider.solve();
		List< ChessboardConfiguration > bestConfigs=bestGreedyMovesProvider.getBestGreedyConfigs();
		List< Move > bestMoves=bestGreedyMovesProvider.getBestGreedyMoves();
		
		for( Move m : bestMoves )
		{			
			play=applyMove( m, turnColor );
			
			if ( nullOriginatorMove )
				originatorMove=m;
			
			lookAhead( depth-1, originatorMove, PiecesColor.getOppositeColor(turnColor), reachableConfigs, null );
			
			undoMove( play );
		}
		
		return null;
	}
	
	protected EvaluationValue lookAheadForSafeMoves( int depth, int plyDepth, EvaluationValue a, EvaluationValue b, PiecesColor turnColor, LookAheadSolution sol, CheckmateSearch checkmateSearch )
	{
		if ( depth<=0 || chessboard.getEvaluator(turnColor).finalState() )
		{
			EvaluationValue evaluationValue = evaluateStaticConfiguration( chessboard, color );
			evaluationValue.setDepth(plyDepth);
			if ( evaluationValue.getValue()==Integer.MAX_VALUE && plyDepth<checkmateSearch.getDepth() )
			{
				checkmateSearch.setDepth(plyDepth);
				checkmateSearch.setSubjectColor(PiecesColor.getOppositeColor(this.color));
			}
			else if ( evaluationValue.getValue()==Integer.MIN_VALUE && plyDepth<checkmateSearch.getDepth() )
			{
				checkmateSearch.setDepth(plyDepth);
				checkmateSearch.setSubjectColor(this.color);
			}
			return evaluationValue;
		}
	
		List< Move > allLegalMoves=chessboard.allLegalMoves( turnColor );
		Play play=null;
		EvaluationValue ans;
		EvaluationValue value= ( turnColor==this.color ) 
								? EvaluationValue.MIN
								: EvaluationValue.MAX;
		
		final List< Move > movesToReduce= (plyDepth==0 && SearchConfigs.DEEP_SEARCH_REDUCTION) ? deepSearchReduction(allLegalMoves, turnColor) : new ArrayList<>();
		int newDepth;
		
		final boolean inCheck=chessboard.getEvaluator(turnColor).kingInCheck();
		
		for( Move m : allLegalMoves )
		{		
			play=applyMove( m, turnColor );

			/************************************/
			
			if ( SearchConfigs.DEEP_SEARCH_REDUCTION )
			{
				if ( movesToReduce.contains(m) )
					newDepth=depth-1;
				else
				{
					final boolean tacticalMove=play.getEatenPiece()!=null;
					final boolean giveCheck=chessboard.getEvaluator( PiecesColor.getOppositeColor(turnColor) ).kingInCheck();
					
					final boolean reduceDeep= tacticalMove||inCheck||giveCheck;
					
					newDepth= ( reduceDeep )
							? depth-2 // deep search reduction
							: depth-1;
				}
			}
			else
				newDepth=depth-1;
			
			/************************************/
			ans = lookAheadForSafeMoves( newDepth, plyDepth+1, a.clone(), b.clone(),	PiecesColor.getOppositeColor(turnColor), null, checkmateSearch );
	
			if ( turnColor==this.color ) // maximizing ...
			{
				value=EvaluationValue.max(	value, ans ).clone();
				a=EvaluationValue.max( a, value ).clone();
			}
			else                         // minimizing ...
			{
				value=EvaluationValue.min(	value, ans ).clone();
				b=EvaluationValue.min( b, value ).clone();
			}
	
			updateLookAheadSolution(sol, m, ans);
	
			undoMove( play );
			
			if ( EvaluationValue.greaterEqual(a,b) )   // cut-off
				break;
		}
	
		return value;
	}
	
	private List< Move > deepSearchReduction( final List< Move > allLegalMoves, final PiecesColor turnColor )
	{
		ChessboardConfiguration currentChessboardConfig=new ChessboardConfiguration(chessboard, null);
		DeepSerachReductionProvider reductionProvider=new DeepSerachReductionProvider(currentChessboardConfig, turnColor);
		Play play=null;
		
		for( Move m : allLegalMoves )
		{			
			play=applyMove( m, turnColor );
			reductionProvider.addChessboardConfiguration( new ChessboardConfiguration(chessboard, m) );
			undoMove( play );
		}
		
		reductionProvider.solve();
		return reductionProvider.getMovesToReduce();
	}
	
	/*protected ChessboardConfiguration lookAhead( final int depth, Move originatorMove, final PiecesColor turnColor )
	{
		if ( depth<=1 )
			return ( chessboard.getEvaluator(turnColor).finalState() )
					? new ChessboardConfiguration(chessboard, originatorMove)
					: null;
		
		List< Move > allLegalMoves=chessboard.allLegalMoves( turnColor );
		Play play=null;
		ChessboardConfiguration configToEvaluate=null;
		
		BestGreedyMovesProvider bestGreedyMovesProvider=new BestGreedyMovesProvider(turnColor);
		final boolean nullOriginatorMove= (originatorMove==null);
		
		for( Move m : allLegalMoves )
		{			
			play=applyMove( m, turnColor );
			
			if ( nullOriginatorMove )
				originatorMove=m;
			
			configToEvaluate=lookAhead( depth-1, originatorMove, PiecesColor.getOppositeColor(turnColor) );
			if ( configToEvaluate==null )
				configToEvaluate=new ChessboardConfiguration(chessboard, originatorMove);
			
			bestGreedyMovesProvider.addChessboardConfiguration(configToEvaluate);
			
			undoMove( play );
		}
		
		bestGreedyMovesProvider.solve();
		List< ChessboardConfiguration > bestConfigs=bestGreedyMovesProvider.getBestGreedyConfigs();
		
		return bestConfigs.get(0);
	}*/
	
	protected void updateGoodSolution( List< Solution >          goodSolutions, 
			   					       final Move                currMove, 
			   					       final LevelWeightStack    currValue )
	{
		if ( goodSolutions!=null )
		{
			Solution newSol=new Solution();
			newSol.setMove( new Move(currMove) );
			newSol.setValue(currValue);
			goodSolutions.add(newSol);
		}
	}
	
	private List< Move > filterGoodMoves( List< Solution > goodSolutions )
	{
		Solution maxSolution=goodSolutions.get(0);
		for ( Solution solution : goodSolutions )
			if ( solution.getValue().grather(maxSolution.getValue()) )
				maxSolution=solution;
		
		List< Move > goodMoves=new ArrayList<>();
		goodMoves.add(maxSolution.getMove());
		maxSolution.getValue().setRange(true);
		
		for ( Solution solution : goodSolutions )
		{
			solution.getValue().setRange(true);
			if ( solution.getValue().equals(maxSolution.getValue()) && solution!=maxSolution )
			{
				goodMoves.add(solution.getMove());
				
				System.out.println();
				System.out.println("GOOD MOVE VALUE: "+solution.getValue());
			}
		}
		
		return goodMoves;
	}
	
	public void printStatistics()
	{
		System.out.println();
		System.out.println("Number of static evaluations         : "+staticEvaluationCount);
		System.out.println("Number of static logical evaluations : "+staticLogicalEvaluationCount);
		System.out.println();
	}
	
	private EvaluationValue evaluateStaticConfiguration( final Chessboard< ChessboardItem > conf, final PiecesColor color )
	{
		StaticChessboardEvaluator evaluator=new ShannonStaticChessboardEvaluator(conf, color);
		++staticEvaluationCount;
		return evaluator.evaluate();
	}
	
	private EvaluationValue evaluateStaticPositionalConfiguration( final Chessboard< ChessboardItem > conf, final PiecesColor color )
	{
		StaticChessboardEvaluator evaluator=new StaticChessboardEvaluator(conf, color);
		++staticEvaluationCount;
		return evaluator.evaluatePositionalConfig();
	}
	
	private void updateLookAheadSolution( final LookAheadSolution sol, final Move currMove, final EvaluationValue currValue )
	{
		if ( sol!=null )
		{
			if ( EvaluationValue.greater( currValue, sol.getValue() ) )
			{
				sol.setValue(currValue.clone());
				sol.getMoves().clear();
				sol.getMoves().add( new Move(currMove) );
			}
			else if ( EvaluationValue.equals( currValue, sol.getValue() ) )
			{
				sol.setValue(currValue.clone());
				sol.getMoves().add( new Move(currMove) );
			}
		}
	}
	
	private EvaluationValue filterMoves( int depth, EvaluationValue a, EvaluationValue b, PiecesColor turnColor,
            						  boolean greedyEvaluationFilter, boolean logicalEvaluation, LookAheadSolution sol )
	{
		
		if ( depth<=0 || chessboard.getEvaluator(turnColor).finalState() )
			return evaluateStaticConfiguration( chessboard, color );
		
		List< Move > allLegalMoves=chessboard.allLegalMoves( turnColor );
		Play play=null;
		EvaluationValue ans;
		EvaluationValue value= ( turnColor==this.color ) 
							   ? EvaluationValue.MIN
							   : EvaluationValue.MAX;
		
		for( Move m : allLegalMoves )
		{			
			play=applyMove( m, turnColor );
			
			ans = filterMoves( depth-1, a.clone(), b.clone(), 
				PiecesColor.getOppositeColor(turnColor), 
				false, false, null );
			
			if ( turnColor==this.color ) // maximizing ...
			{
				value=EvaluationValue.max(	value, ans ).clone();
				a=EvaluationValue.max( a, value ).clone();
			}
			else                         // minimizing ...
			{
				value=EvaluationValue.min(	value, ans ).clone();
				b=EvaluationValue.min( b, value ).clone();
			}
			
			updateLookAheadSolution(sol, m, ans);
			
			undoMove( play );
			if ( EvaluationValue.greaterEqual(a,b) )   // cut-off
				break;
		}
		
		return value;
	}
	
	/*private List< Move > filterMoves( final List< Move > allLegalMoves, final PiecesColor turnColor )
	{
		List< Move > goodMoves=new ArrayList<>();
		
		if ( allLegalMoves.isEmpty() )
			return goodMoves;
		
		Map< Move, Integer > moveValue=new HashMap<>();
		Play play;
		
		for( Move m : allLegalMoves )
		{			
			play=applyMove( m, turnColor );
			
			final EvaluationValue evaluationValue=evaluateStaticConfiguration( chessboard, color );
			moveValue.put(m, evaluationValue.getValue());
			
			undoMove( play );
		}
		
		Move bestMove;
		int bestValue;
		int currValue;
		
		final boolean maximizing=(turnColor==color);
		final int NEW_N=(int) (allLegalMoves.size()*0.8f);
		
		while( goodMoves.size()<NEW_N )
		{
			bestMove=moveValue.keySet().iterator().next();
			bestValue=moveValue.get(bestMove);
			
			for ( Move key : moveValue.keySet() )
			{
				currValue=moveValue.get(key);
				if ( (currValue>bestValue && maximizing) ||
						(currValue<bestValue && !maximizing) )
				{
					bestMove=key;
					bestValue=currValue;
				}
			}
			
			goodMoves.add(bestMove);
			moveValue.remove(bestMove);
		}
		
		return goodMoves;
	}*/

	/*@Override
	protected LevelWeightStack lookAhead( int depth, LevelWeightStack a, LevelWeightStack b, PiecesColor turnColor,
										  boolean greedyEvaluationFilter, boolean logicalEvaluation, Solution sol )
	{
		
		if ( depth<=0 || chessboard.getEvaluator(turnColor).finalState() )
			return evaluateConfiguration( chessboard );
		
		List< Move > allLegalMoves=chessboard.allLegalMoves( turnColor );
		Play play=null;
		LevelWeightStack ans;
		LevelWeightStack value= ( turnColor==this.color ) 
								? LevelWeightStack.MIN_STACK 
								: LevelWeightStack.MAX_STACK;
		
		
		EvaluationASPProvider evaluationProvider=null;
		List< Move > bestGeedyMoves=null;
		
		final boolean leafEvaluation=( depth<=1 || 
									   chessboard.getEvaluator(turnColor).finalState() || 
									   evaluationProvider!=null ) && !greedyEvaluationFilter && logicalEvaluation;
		
		if ( greedyEvaluationFilter && !leafEvaluation )
			bestGeedyMoves=filterBestGreedyMoves( allLegalMoves, turnColor );
		if (bestGeedyMoves!=null) System.out.println("INTUITIVE MOVES: "+bestGeedyMoves);
		for( Move m : allLegalMoves )
		{
			if ( bestGeedyMoves!=null && !bestGeedyMoves.contains(m) )   // cut-off
				continue;
			
			play=applyMove( m, turnColor );
			
			if ( leafEvaluation && false )
			{
				if ( evaluationProvider==null )
					evaluationProvider=new EvaluationASPProvider( turnColor );
				
				evaluationProvider.addChessboardConfiguration( new ChessboardConfiguration( chessboard, m ) );
			}
			else
			{
				final boolean logicalEvaluationNext=( (bestGeedyMoves!=null && bestGeedyMoves.contains(m)) || logicalEvaluation );
				
				int nextDepth=depth-1;
				if ( !logicalEvaluationNext && !logicalEvaluation && greedyEvaluationFilter )
					;//nextDepth+=1; TODO: + next depth
				
				ans = lookAhead( nextDepth, 
						a.cloneStack(), 
						b.cloneStack(), 
								 PiecesColor.getOppositeColor(turnColor), 
								 false, logicalEvaluationNext, null );
			
				if ( turnColor==this.color ) // maximizing ...
				{
					value=LevelWeightStack.max(	value, ans );
					a=LevelWeightStack.max( a, value );
				}
				else                         // minimizing ...
				{
					value=LevelWeightStack.min(	value, ans );
					b=LevelWeightStack.min( b, value );
				}
				
				updateSolution(sol, m, value);
			}
			
			undoMove( play );
			
			if ( a.gratherEqual( b ) )   // cut-off
				break;
		}
		
		if ( evaluationProvider!=null )
		{
			evaluationProvider.solve();++n;
			
			value=LevelWeightStack.max( value, evaluationProvider.getBestChessboardConfigurationValue() ); System.out.println("BEST VALUE: "+value);
			updateSolution(sol, evaluationProvider.getBestChessboardConfiguration().getOriginatorMove(), value);
		}
			
		return value;
	}*/
}
