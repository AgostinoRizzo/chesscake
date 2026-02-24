/**
 * 
 */
package it.unical.mat.chesscake.core.gameplay;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Stack;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import javax.swing.JOptionPane;

import it.unical.mat.chesscake.ai.asp.agent.ASPChessAgent;
import it.unical.mat.chesscake.ai.asp.agent.ASPGreedyChessAgent;
import it.unical.mat.chesscake.ai.asp.agent.AgentCallback;
import it.unical.mat.chesscake.core.objects.Chessboard;
import it.unical.mat.chesscake.core.objects.ChessboardItem;
import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.Piece;
import it.unical.mat.chesscake.core.objects.PiecesColor;
import it.unical.mat.chesscake.core.objects.StandardChessboard;

/**
 * @author Agostino
 *
 */
public class Match implements AgentCallback
{
	private static Match instance=null;
	private static Random rn=new Random();
	
	private Chessboard< ChessboardItem > chessboard=null;
	private PiecesColor turn=null;
	private MatchConfig matchConfig=null;
	private ASPChessAgent[] agents=null;
	
	private Stack< Play > undoPlays=null;
	private Stack< Play > redoPlays=null;
	
	private AgentCallback callback=null;
	
	private List< ReasoningStatement > reasoningStatements=null;
	
	private Lock lock=new ReentrantLock();
	
	private static final int WHITE_AGENT = 0;
	private static final int BLACK_AGENT = 1;
	
	
	public static Match getInstance()
	{
		if ( instance==null )
			instance=new Match();
		return instance;
	}
	
	private Match()
	{
		lock.lock();
		chessboard=new StandardChessboard();
		matchConfig=MatchConfig.newHumanMatch();
		undoPlays=new Stack<>();
		redoPlays=new Stack<>();
		reasoningStatements=new ArrayList<>();
		chessboard.clear();
		turn=PiecesColor.WHITE;
		agents=new ASPChessAgent[2];
		agents[WHITE_AGENT]=null;
		agents[BLACK_AGENT]=null;
		lock.unlock();
	}
	
	public Chessboard<ChessboardItem> getChessboard() // TODO: make it thread safe.
	{
		return chessboard;
	}
	
	public void onNewMatch( final MatchConfig matchConfig )
	{
		lock.lock();
		
		this.matchConfig=matchConfig;
		
		agents[WHITE_AGENT]=createASPChessAgent( PiecesColor.WHITE );
		agents[BLACK_AGENT]=createASPChessAgent( PiecesColor.BLACK );
		
		chessboard.setup();
		turn=PiecesColor.WHITE;
		undoPlays.clear();
		redoPlays.clear();
		
		lock.unlock();
	}
	
	public PiecesColor getTurn()
	{
		try
		{
			lock.lock();
			return turn;
		} 
		finally
		{ lock.unlock(); }
	}
	
	public Piece apply( final Move m )
	{
		try
		{
			lock.lock();
			
			if ( m==null )
				return null;
		
			Piece eatenPiece=null;
			ChessboardItem item=chessboard.getItem( m.getFrom() );
			if ( item instanceof Piece && ((Piece)item).getColor()==turn )
			{
				eatenPiece=chessboard.apply(m);
				Play p=new Play(m, eatenPiece, turn);
				undoPlays.push(p);
				redoPlays.clear();
				turn=PiecesColor.getOppositeColor(turn);
				if ( chessboard.getEvaluator(turn).checkMate() )
					JOptionPane.showMessageDialog(null, "Checkmate! "+PiecesColor.getOppositeColor(turn).toString()+" wins!");
			}
			return eatenPiece;
		} 
		finally
		{
			lock.unlock();
		}
	}
	
	public Move applyRandomMove()
	{
		try
		{
			lock.lock();
			Move rm=getRandomMove();
			apply( rm );
			return rm;
		} 
		finally
		{ lock.unlock(); }
	}
	
	public List< Move > getAllLegalMoves()
	{
		try
		{
			lock.lock();
			return chessboard.allLegalMoves( turn );
		} 
		finally
		{ lock.unlock(); }
		
	}
	
	public Move getRandomMove()
	{
		List< Move > allLegalMoves=getAllLegalMoves();
		if ( allLegalMoves.isEmpty() )
			return null;
		return allLegalMoves.get( rn.nextInt(allLegalMoves.size()) ); // TODO: make it thread safe.
	}
	
	public MatchType getMatchType()
	{
		try
		{
			lock.lock();
			return matchConfig.getMatchType();
		} 
		finally
		{ lock.unlock(); }
	}
	
	public void setAgentStyleFactors( final PiecesColor color, final double[] factors )
	{
		try
		{
			lock.lock();
			ASPChessAgent agent= (color==PiecesColor.WHITE) 
								? agents[WHITE_AGENT]
								: agents[BLACK_AGENT];
			agent.setAttackDefenseFactor( factors[0] );
			agent.setTacticFactor( factors[1] );
			agent.setStrategyFactor( factors[2] );
		} finally
		{
			lock.unlock();
		}
	}
	
	public void undo()
	{
		try
		{
			lock.lock();
			
			if ( undoPlays.isEmpty() )
				return;
			
			final int TIMES= (matchConfig.getMatchType()==MatchType.HUMAN_VS_MACHINE)
							 ? 2 : 1;
			for( int i=0; i<TIMES; ++i )
			{
				Play undoPlay=undoPlays.pop();
				Move undoMove=undoPlay.getMove();
				undoMove.reverse();
				undoMove.apply(chessboard);
				undoMove.reverse();
				Piece eatenPiece=undoPlay.getEatenPiece();
				if ( eatenPiece!=null )
					chessboard.setItem( undoMove.getTo(), eatenPiece );
				turn=undoPlay.getTurn();//PiecesColor.getOppositeColor( undoPlay.getTurn() );
				redoPlays.push(undoPlay);
			}
		} 
		finally
		{
			lock.unlock();
		}
	}
	
	public void redo()
	{
		try
		{
			lock.lock();
			
			final int TIMES= (matchConfig.getMatchType()==MatchType.HUMAN_VS_MACHINE)
					 ? 2 : 1;
			for( int i=0; i<TIMES; ++i )
			{
				if ( redoPlays.isEmpty() )
					return;
				Play redoPlay=redoPlays.pop();
				Move redoMove=redoPlay.getMove();
				redoPlay.setEatenPiece( redoMove.apply(chessboard) );
				turn=PiecesColor.getOppositeColor( redoPlay.getTurn() );
				undoPlays.push(redoPlay);
			}
		} 
		finally
		{
			lock.unlock();
		}
		
	}
	
	public final Stack<Play> getHistory() // TODO: make it thead safe.
	{
		return undoPlays;
	}
	
	public List<ReasoningStatement> getReasoningStatements()
	{
		return reasoningStatements;
	}
	
	public boolean ASPAgentTurn()
	{
		try
		{
			lock.lock();
			return (turn==PiecesColor.WHITE) 
					? agents[WHITE_AGENT]!=null
					: agents[BLACK_AGENT]!=null;
		} finally
		{
			lock.unlock();
		}
	}
	
	public void ASPAgentPlay( AgentCallback callback )
	{
		try
		{
			lock.lock();
			
			if ( !ASPAgentTurn() || 
					chessboard.getEvaluator(turn).finalState() || 
					chessboard.getEvaluator(PiecesColor.getOppositeColor(turn)).finalState() )
				return;
			
			this.callback=callback;
			ASPChessAgent agent= (turn==PiecesColor.WHITE)
								 ? agents[WHITE_AGENT]
								 : agents[BLACK_AGENT];
	
			agent.setHistory( getHistory() );
			agent.solve( this );
		} 
		finally
		{
			lock.unlock();
		}
	}
	
	@Override
	public void onAgentPlay( Move m )
	{
		lock.lock();
		
		//m=getRandomMove();
		apply(m);
		
		if ( callback!=null )
		{
			lock.unlock();
			callback.onAgentPlay( m );
		}
	}
	
	@Override
	public void aquireLock()
	{
		lock.lock();
	}
	
	@Override
	public void releaseLock()
	{
		lock.unlock();
	}
	
	public ASPChessAgent getCurrentAgent()
	{
		return (turn==PiecesColor.WHITE)
				 ? agents[WHITE_AGENT]
				 : agents[BLACK_AGENT];
	}
	
	private ASPChessAgent createASPChessAgent( final PiecesColor color )
	{
		try
		{
			lock.lock();
			if ( matchConfig.getPlayer( color )==PlayerType.MACHINE ) 
				return new ASPGreedyChessAgent(chessboard, color );
			return null;
		} 
		finally
		{
			lock.unlock();
		}
		
	}
}
