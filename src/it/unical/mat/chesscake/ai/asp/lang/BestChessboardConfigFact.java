/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.lang;

import it.unical.mat.embasp.languages.Id;
import it.unical.mat.embasp.languages.Param;

/**
 * @author Agostino
 *
 */
@Id("isBestChessboardConf")
public class BestChessboardConfigFact
{
	@Param(0)
	int configId;
	
	public int getConfigId()
	{
		return configId;
	}
	
	public void setConfigId(int configId)
	{
		this.configId = configId;
	}
}
