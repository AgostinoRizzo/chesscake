/**
 * 
 */
package it.unical.mat.chesscake.core.gameplay;

import it.unical.mat.chesscake.core.objects.PiecesColor;

/**
 * @author Agostino
 *
 */
public class MatchConfig
{
	private PlayerType whitePlayer=null;
	private PlayerType blackPlayer=null;
	
	public MatchConfig( final PlayerType whitePlayer,
						final PlayerType blackPlayer )
	{
		this.whitePlayer=whitePlayer;
		this.blackPlayer=blackPlayer;
	}
	
	public MatchType getMatchType()
	{
		if ( whitePlayer==blackPlayer )
			return ( whitePlayer==PlayerType.HUMAN )
					? MatchType.HUMAN_VS_HUMAN
					: MatchType.MACHINE_VS_MACHINE;
		return MatchType.HUMAN_VS_MACHINE;
	}
	
	public PlayerType getWhitePlayer()
	{
		return whitePlayer;
	}
	
	public PlayerType getBlackPlayer()
	{
		return blackPlayer;
	}
	
	public PlayerType getPlayer( final PiecesColor color )
	{
		return ( color==PiecesColor.WHITE ) ? whitePlayer : blackPlayer;
	}
	
	public static MatchConfig newHumanMatch()
	{
		return new MatchConfig(PlayerType.HUMAN, PlayerType.HUMAN);
	}
}
