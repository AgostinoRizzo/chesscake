/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.lang;

/**
 * @author Agostino
 *
 */
public class ASPConfig
{
	public static final int     MAX_LEVEL = 12;
	public static final int[]   MAX_LEVELS_WEIGHTS=new int[ MAX_LEVEL ];
	public static final float[] LOWER_BOUNDS_USAGE=new float[ MAX_LEVEL ];
	
	private static final int    UNDEF_MAX_WEIGHT = -1;
	
	/* DEFENSE CONFIGS */
	public static final int   DEFENSE_LEVEL             = 12;
	public static final int   DEFENSE_MAX_WEIGHT        = 40; // 80
	public static final float DEFENSE_LOWER_BOUND_USAGE = 0.34f;
	
	/* ATTACK CONFIGS */
	public static final int   ATTACK_LEVEL             = 11;
	public static final int   ATTACK_MAX_WEIGHT        = 40;
	public static final float ATTACK_LOWER_BOUND_USAGE = 0.35f;
	
	/* STRATEGY CONFIGS */
	public static final int   MY_STRATEGY_LEVEL             =  2;
	public static final int   MY_STRATEGY_MAX_WEIGHT        = UNDEF_MAX_WEIGHT;
	public static final float MY_STRATEGY_LOWER_BOUND_USAGE = 1.0f;
	
	public static final int   ENEMY_STRATEGY_LEVEL             =  1;
	public static final int   ENEMY_STRATEGY_MAX_WEIGHT        = UNDEF_MAX_WEIGHT;
	public static final float ENEMY_STRATEGY_LOWER_BOUND_USAGE = 1.0f;
	
	static
	{
		for( int i=0; i<MAX_LEVEL; ++i )
		{
			MAX_LEVELS_WEIGHTS[i]=UNDEF_MAX_WEIGHT;
			LOWER_BOUNDS_USAGE[i]=1.0f;
		}
		
		MAX_LEVELS_WEIGHTS[ DEFENSE_LEVEL-1 ] = DEFENSE_MAX_WEIGHT;
		LOWER_BOUNDS_USAGE[ DEFENSE_LEVEL-1 ] = DEFENSE_LOWER_BOUND_USAGE;
		
		MAX_LEVELS_WEIGHTS[ ATTACK_LEVEL-1 ] = ATTACK_MAX_WEIGHT;
		LOWER_BOUNDS_USAGE[ ATTACK_LEVEL-1 ] = ATTACK_LOWER_BOUND_USAGE;
		
		MAX_LEVELS_WEIGHTS[ MY_STRATEGY_LEVEL-1 ] = MY_STRATEGY_MAX_WEIGHT;
		LOWER_BOUNDS_USAGE[ MY_STRATEGY_LEVEL-1 ] = MY_STRATEGY_LOWER_BOUND_USAGE;
		
		MAX_LEVELS_WEIGHTS[ ENEMY_STRATEGY_LEVEL-1 ] = ENEMY_STRATEGY_MAX_WEIGHT;
		LOWER_BOUNDS_USAGE[ ENEMY_STRATEGY_LEVEL-1 ] = ENEMY_STRATEGY_LOWER_BOUND_USAGE;
	}
	/* level: 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12 */
}
