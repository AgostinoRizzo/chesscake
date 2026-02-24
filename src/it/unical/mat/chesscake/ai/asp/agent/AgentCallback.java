/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.agent;

import it.unical.mat.chesscake.core.objects.Move;

/**
 * @author Agostino
 *
 */
public interface AgentCallback
{
	public void onAgentPlay( final Move m );
	public void aquireLock();
	public void releaseLock();
}
