/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.search;

/**
 * @author Agostino
 *
 */
public class SearchConfigs
{
	public static boolean FIND_SAFE_MOVES;
	public static boolean DEEP_SEARCH_REDUCTION;
	public static int     SAFE_MOVES_SEARCH_DEPTH;
	
	public static boolean OPTIMIZED_MATCH_DEEP_SEARCH;
	public static boolean SAFE_MOVES_PRUNING;
	public static boolean GREEDY_MOVES_PRUNING;
	public static int     MATCH_SEARCH_DEPTH;
	
	public static int     ATTACK_LEVEL;
	public static int     TACTIC_LEVEL;
	public static int     STRATEGY_LEVEL;
	
	public static String     SAFE_MOVES_STATIC_EVALUATIONS;
	public static String     SAFE_MOVES_COUNT;
	public static String     SAFE_MOVES_REACHABLE_SCORE;
	public static String     SAFE_MOVES_CHECKMATE;
	
	public static String getScoreLabel( final int score )
	{
		if ( score==Integer.MAX_VALUE )
			return "+infinity";
		if ( score==Integer.MIN_VALUE )
			return "-infinity";
		return Integer.toString(score);
	}
}
