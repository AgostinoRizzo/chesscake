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
@Id("evaluation")
public class ASPEvaluationFact
{
	@Param(0)
	private String feature;
	@Param(1)
	private int value;
	public String getFeature()
	{
		return feature;
	}
	public void setFeature(String feature)
	{
		this.feature = feature;
	}
	public int getValue()
	{
		return value;
	}
	public void setValue(int value)
	{
		this.value = value;
	}
}
