/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.provider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import it.unical.mat.chesscake.ai.asp.lang.ASPResources;
import it.unical.mat.chesscake.ai.asp.lang.BestChessboardConfigFact;
import it.unical.mat.chesscake.ai.asp.lang.LevelWeightStack;
import it.unical.mat.chesscake.ai.asp.search.SearchConfigs;
import it.unical.mat.chesscake.core.objects.Bishop;
import it.unical.mat.chesscake.core.objects.ChessboardConfiguration;
import it.unical.mat.chesscake.core.objects.King;
import it.unical.mat.chesscake.core.objects.Knight;
import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.Pawn;
import it.unical.mat.chesscake.core.objects.Piece;
import it.unical.mat.chesscake.core.objects.PieceType;
import it.unical.mat.chesscake.core.objects.PiecesColor;
import it.unical.mat.chesscake.core.objects.Queen;
import it.unical.mat.chesscake.core.objects.Rook;
import it.unical.mat.chesscake.core.objects.Square;
import it.unical.mat.embasp.base.InputProgram;
import it.unical.mat.embasp.base.OptionDescriptor;
import it.unical.mat.embasp.base.Output;
import it.unical.mat.embasp.languages.asp.AnswerSet;
import it.unical.mat.embasp.languages.asp.AnswerSets;

/**
 * @author Agostino
 *
 */
public class EvaluationASPProvider extends AbstractASPProvider
{
	protected final String OPTION = "-silent -n=1 -filter=isBestChessboardConf";
	protected static InputProgram inputProgram=null;
	
	protected Map< Integer, ChessboardConfiguration > chessboardConfigurations=new HashMap<>();
	protected PiecesColor agentColor=null;
	protected int playCount=0;
	protected int bestConfigurationId=-1;
	protected LevelWeightStack bestConfigurationValue=null;
	
	public EvaluationASPProvider( final PiecesColor agentColor, final int playCount )
	{
		this.agentColor=agentColor;
		this.playCount=playCount;
	}
	

	public void addChessboardConfiguration( final ChessboardConfiguration chessboardConfiguration )
	{
		chessboardConfigurations.put( chessboardConfigurations.size()+1, chessboardConfiguration );
	}
	
	@Override
	public void solve()
	{
		bestConfigurationId=-1;
		bestConfigurationValue=null;
		
		if ( chessboardConfigurations.isEmpty() )
			return;
			
		handler.removeAll();
		handler.addProgram( inputProgram );
		
		for ( Integer k : chessboardConfigurations.keySet() )
		{
			handler.addProgram( new InputProgram( 
					getChessboardConfigurationFacts( chessboardConfigurations.get(k), k) ) );
			handler.addProgram( new InputProgram( 
					getPiecesPlacementBonusesFacts( chessboardConfigurations.get(k), k) ) );
		}
		
		handler.addProgram( new InputProgram( getAgentColorFact(agentColor) ) );
		handler.addProgram( new InputProgram( getPlayCountFact(playCount) ) );
		
		handler.addOption( new OptionDescriptor( getHandlerOptions() ) );
		
		final Output out=handler.startSync();
		if ( !(out instanceof AnswerSets) )
			return;
		
		final List<AnswerSet> answerSets=( (AnswerSets) out).getAnswersets();
		if ( answerSets.isEmpty() )
			return;
		
		Set<Object> atoms;
		try
		{
			atoms = answerSets.get(0).getAtoms();
			if ( !atoms.isEmpty() )
			{
				List< BestChessboardConfigFact > bestConfigs=new ArrayList<>();
				for( final Object obj : atoms )
					if ( obj instanceof BestChessboardConfigFact )
						bestConfigs.add( (BestChessboardConfigFact) obj );
				
				if ( !bestConfigs.isEmpty() )
				{
					BestChessboardConfigFact bestChessboardConfig=bestConfigs.get(0);
					
					bestConfigurationId=bestChessboardConfig.getConfigId();
					//bestConfigurationValue=0;
					
					Map< Integer, LevelWeightStack > lw=parseLevelWeightStacks(out.getOutput());
					bestConfigurationValue= ( lw.isEmpty() ) ? null : lw.get(bestConfigurationId);
					//System.out.println(bestConfigurationValue);
					//System.out.println( lw );
				}
			}
		} 
		catch ( Exception e)
		{
			e.printStackTrace();
		}
		
	}
	
	public ChessboardConfiguration getBestChessboardConfiguration()
	{
		return ( bestConfigurationId>=1 ) ? chessboardConfigurations.get(bestConfigurationId) : null;
	}
	
	public LevelWeightStack getBestChessboardConfigurationValue()
	{
		return bestConfigurationValue;//.simplify();
	}
	
	protected String getHandlerOptions()
	{
		return OPTION;
	}
	
	protected static String getChessboardConfigurationFacts( final ChessboardConfiguration configuration, final int configurationId )
	{ return getChessboardConfigurationFacts( configuration, configurationId, null ); }
	
	protected static String getChessboardConfigurationFacts( final ChessboardConfiguration configuration, final int configurationId, String predicateName )
	{
		StringBuilder facts=new StringBuilder();
		final char[][] hashEncoding=configuration.getHashEncoding();
		
		if ( predicateName==null || predicateName=="" )
			predicateName="piece";
		
		char h;
		int c;
		for( int r=0; r<hashEncoding.length; ++r )
			for( c=0; c<hashEncoding[r].length; ++c )
			{
				h=hashEncoding[r][c];
				if ( h!=' ' )
					facts.append( predicateName+"("+ (r+1) +", "+ (c+1) +", "+ 
								   getStringPieceTypeFromHashEncoding(h) +", "+ getStringPieceColorFromHashEncoding(h) +", "+ 
								   configurationId +").\n" );
			}
		
		return facts.toString();
	}
	
	protected static String getMoveConfigurationFacts( final Move move, final int configurationId )
	{
		StringBuilder facts=new StringBuilder();
		
		final Square from=move.getFrom();
		final Square to=move.getTo();
		facts.append( "move("+ (from.getRow()+1) +", "+ (from.getCol()+1) +", "
									+ (to.getRow()+1) +", "+ (to.getCol()+1) +", "+ configurationId +").\n"  );
		
		return facts.toString();
	}
	
	protected static String getAllMovesConfigurationFacts( final List< Move > allMoves, final int configurationId )
	{ return getAllMovesConfigurationFacts( allMoves, configurationId, null ); }
	
	protected static String getAllMovesConfigurationFacts( final List< Move > allMoves, final int configurationId, String predicateName )
	{
		StringBuilder facts=new StringBuilder();
		
		if ( predicateName==null || predicateName=="" )
			predicateName="legalMove";
		
		for ( Move m : allMoves )
		{
			final Square from=m.getFrom();
			final Square to=m.getTo();
			facts.append( predicateName+"("+ (from.getRow()+1) +", "+ (from.getCol()+1) +", "
										+ (to.getRow()+1) +", "+ (to.getCol()+1) +", "+ configurationId +").\n"  );
		}
		
		return facts.toString();
	}
	
	protected static String getCapturedPieceFacts( final Piece eatenPiece, final int configurationId )
	{
		if ( eatenPiece==null )
			return "";
		
		StringBuilder facts=new StringBuilder();
		
		facts.append( "capturedPiece("+ getStringPieceType(eatenPiece.getType()) +").\n"  );
		
		return facts.toString();
	}
	
	protected static String getAgentColorFact( final PiecesColor color )
	{ return getAgentColorFact( color, null ); }
	
	protected static String getAgentColorFact( final PiecesColor color, String predicateName )
	{
		if ( predicateName==null || predicateName=="" )
			predicateName="agentColor";
		
		return ( color==PiecesColor.WHITE )
			   ? predicateName+"(white).\n"
			   : predicateName+"(black).\n";
	}
	
	protected static String getAiPersonalityPrioritiesFacts()
	{
		StringBuilder ans=new StringBuilder();
		ans.append( "attackPriority("+ getPersonalityFeatureASPLevel(ATTACK_FEATURE) +").\n" );
		ans.append( "tacticPriority("+ getPersonalityFeatureASPLevel(TACTIC_FEATURE) +").\n" );
		ans.append( "strategyPriority("+ getPersonalityFeatureASPLevel(STRATEGY_FEATURE) +").\n" );
		return ans.toString();
	}
	
	protected static String getPlayCountFact( final int playCount )
	{
		return "playCount("+ playCount +").\n";
	}
	
	protected static String getPiecesPlacementBonusesFacts( final ChessboardConfiguration configuration, final int configurationId )
	{
		StringBuilder facts=new StringBuilder();
		final char[][] hashEncoding=configuration.getHashEncoding();
		
		char h;
		int c;
		int i;
		int bonus;
		int[] pBonus= { 0, 0 }, nBonus= { 0, 0 };
		
		for( int r=0; r<hashEncoding.length; ++r )
			for( c=0; c<hashEncoding[r].length; ++c )
			{
				h=hashEncoding[r][c];
				if ( h!=' ' )
				{
					bonus=getPiecePlacementBonusFromHashEncoding(h, r, c);
					
					i= ( Character.isLowerCase(h) ) ? 0 : 1;
					if ( bonus>=0 )
						pBonus[i]+=bonus;
					else
						nBonus[i]+=(-bonus);
	
				}	
			}
		
		/*Random rn=new Random();
		pBonus[0]=pBonus[0]*5/80;
		pBonus[1]=pBonus[1]*5/80;
		nBonus[0]=nBonus[0]*5/80;
		nBonus[1]=nBonus[1]*5/80;*/
		
		facts.append( "totalPiecePlacementBonus("+ Integer.toString(pBonus[0]) +", p, white, "+ configurationId +").\n" );
		facts.append( "totalPiecePlacementBonus("+ Integer.toString(nBonus[0]) +", n, white, "+ configurationId +").\n" );
		
		facts.append( "totalPiecePlacementBonus("+ Integer.toString(pBonus[1]) +", p, black, "+ configurationId +").\n" );
		facts.append( "totalPiecePlacementBonus("+ Integer.toString(nBonus[1]) +", n, black, "+ configurationId +").\n" );
		
		return facts.toString();
		
	}
	
	private static String getStringPieceTypeFromHashEncoding( char h )
	{
		h=Character.toLowerCase(h);
		
		switch (h)
		{
		case 'p': return "pawn";
		case 'n': return "knight";
		case 'b': return "bishop";
		case 'r': return "rook";
		case 'q': return "queen";
		case 'k': return "king";
		default: return "";
		}
	}
	
	private static String getStringPieceType( final PieceType type )
	{
		switch (type)
		{
		case PAWN: return "pawn";
		case KNIGHT: return "knight";
		case BISHOP: return "bishop";
		case ROOK: return "rook";
		case QUEEN: return "queen";
		case KING: return "king";
		default: return "";
		}
	}
	
	private static int getPiecePlacementBonusFromHashEncoding( char h, final int r, final int c ) // TODO
	{
		final PiecesColor color= ( Character.isLowerCase(h) ) 
								 ? PiecesColor.WHITE
								 : PiecesColor.BLACK;
		h=Character.toLowerCase(h);
		final Square location=new Square( r, c );
		
		switch (h)
		{
		case 'p': return Pawn.getPlacementBonus( location, color );
		case 'n': return Knight.getPlacementBonus( location, color );
		case 'b': return Bishop.getPlacementBonus( location, color );
		case 'r': return Rook.getPlacementBonus( location, color );
		case 'q': return Queen.getPlacementBonus( location, color );
		case 'k': return King.getPlacementBonus( location, color );
		default : return 0;
		}
	}
	
	private static String getStringPiecePlacementBonusFromHashEncoding( char h, final int r, final int c ) // TODO
	{
		final PiecesColor color= ( Character.isLowerCase(h) ) 
								 ? PiecesColor.WHITE
								 : PiecesColor.BLACK;
		h=Character.toLowerCase(h);
		final Square location=new Square( r, c );
		int bonus;
		
		switch (h)
		{
		case 'p': bonus=Pawn.getPlacementBonus( location, color ); break;
		case 'n': bonus=Knight.getPlacementBonus( location, color ); break;
		case 'b': bonus=Bishop.getPlacementBonus( location, color ); break;
		case 'r': bonus=Rook.getPlacementBonus( location, color ); break;
		case 'q': bonus=Queen.getPlacementBonus( location, color ); break;
		case 'k': bonus=King.getPlacementBonus( location, color ); break;
		default : bonus=0;
		}
		
		final char pos_neg= ( bonus>=0 ) ? 'p' : 'n';
		
		return ( Integer.toString( Math.abs(bonus) ) +" ,"+ pos_neg );
	}
	
	private static String getStringPieceColorFromHashEncoding( final char h )
	{
		return ( Character.isLowerCase(h) ) ? "white" : "black";
	}
	
	protected static Map< Integer, LevelWeightStack > parseLevelWeightStacks( final String out )
	{
		return parseLevelWeightStacks(out, "isBestChessboardConf");
	}
	protected static Map< Integer, LevelWeightStack > parseLevelWeightStacks( final String out, final String answersetIdPredName )
	{
		Map< Integer, LevelWeightStack > levelWeightStacks=new HashMap<>();
		
		int i=out.indexOf( '{', 0 );
		int j;
		int weight, level, asId;
		LevelWeightStack levelWeightstack= ( i>=0 ) ? new LevelWeightStack() : null;
		
		i=out.indexOf(answersetIdPredName, i);
		i=out.indexOf( '(', i );
		j=out.indexOf( ')', i );
		
		asId=Integer.parseUnsignedInt( out.substring( i+1, j) );
		
		i=out.indexOf( '<', i );
		
		while( i>=0 )
		{		
			i+=2;
			j=out.indexOf( ':', i );
			
			weight=Integer.parseUnsignedInt( out.substring( i, j) );
			
			i=j+1;
			j=out.indexOf( ']', i );
			
			level=Integer.parseUnsignedInt( out.substring( i, j ) );
			
			levelWeightstack.put( level, weight );
			
			i=j+1;
			
			if ( out.charAt(i)!=',' )
			{
				levelWeightStacks.put( asId, levelWeightstack );
				i=out.indexOf( '{', i );
				if ( i>=0 )
				{
					i=out.indexOf(answersetIdPredName, i);
					i=out.indexOf( '(', i );
					j=out.indexOf( ')', i );
					
					asId=Integer.parseUnsignedInt( out.substring( i+1, j) );
					
					i=out.indexOf( '<', i );
					
					levelWeightstack=new LevelWeightStack();
				}
			}
		}
		
		return levelWeightStacks;
	}
	
	protected static Map< Move, LevelWeightStack > parseChooseMoveLevelWeightStacks( final String out, final String answersetIdPredName )
	{
		Map< Move, LevelWeightStack > levelWeightStacks=new HashMap<>();
		
		int i=out.indexOf( '{', 0 );
		int j;
		int weight, level;
		Move asId;
		LevelWeightStack levelWeightstack= ( i>=0 ) ? new LevelWeightStack() : null;
		
		i=out.indexOf(answersetIdPredName, i);
		i=out.indexOf( '(', i );
		j=out.indexOf( ')', i );
		
		asId=Move.parseMove( out.substring( i+1, j) );
		
		i=out.indexOf( '<', i );
		
		while( i>=0 )
		{		
			i+=2;
			j=out.indexOf( ':', i );
			
			weight=Integer.parseUnsignedInt( out.substring( i, j) );
			
			i=j+1;
			j=out.indexOf( ']', i );
			
			level=Integer.parseUnsignedInt( out.substring( i, j ) );
			
			levelWeightstack.put( level, weight );
			
			i=j+1;
			
			if ( out.charAt(i)!=',' )
			{
				levelWeightStacks.put( asId, levelWeightstack );
				i=out.indexOf( '{', i );
				if ( i>=0 )
				{
					i=out.indexOf(answersetIdPredName, i);
					i=out.indexOf( '(', i );
					j=out.indexOf( ')', i );
					
					asId=Move.parseMove( out.substring( i+1, j) );
					
					i=out.indexOf( '<', i );
					
					levelWeightstack=new LevelWeightStack();
				}
			}
		}
		
		return levelWeightStacks;
	}
	
	private static int getValueFromLevelWeight( final LevelWeightStack weightLevelStack )
	{
		int value=0;
		for ( Integer k : weightLevelStack.keySet() )
			value += weightLevelStack.get(k);
		return Integer.MAX_VALUE-value;
	}
	
	private static final byte ATTACK_FEATURE=0, TACTIC_FEATURE=1, STRATEGY_FEATURE=2;
	private static final byte[] REQ_LEVELS= { 1, 3, 4 };
	private static final int PERSONALITY_MAX_ASP_LEVEL=8;
	
	private static int getPersonalityFeatureASPLevel( final byte feature )
	{
		final byte f_high=getPersonalityFeatureFromLevel(3);
		final byte f_med=getPersonalityFeatureFromLevel(2);
		final byte f_low=getPersonalityFeatureFromLevel(1);
		
		final byte[] SORTED_FEATURES= { f_high, f_med, f_low };
		
		int k=0;
		for( int i=0; i<3; ++i )
			if ( SORTED_FEATURES[i]==feature )
				return PERSONALITY_MAX_ASP_LEVEL-k;
			else
				k+= REQ_LEVELS[SORTED_FEATURES[i]];
			
		return PERSONALITY_MAX_ASP_LEVEL;
	}
	
	private static byte getPersonalityFeatureFromLevel( final int level )
	{
		if ( SearchConfigs.ATTACK_LEVEL==level )
			return ATTACK_FEATURE;
		else if ( SearchConfigs.TACTIC_LEVEL==level )
			return TACTIC_FEATURE;
		else if ( SearchConfigs.STRATEGY_LEVEL==level )
			return STRATEGY_FEATURE;
		return ATTACK_FEATURE;
	}
}
