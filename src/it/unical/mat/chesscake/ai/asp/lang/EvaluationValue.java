/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.lang;

/**
 * @author Agostino
 *
 */
public class EvaluationValue
{
	private static final int RANGE=0;//136;
	private static final int MAX_VALUE=Integer.MAX_VALUE-RANGE;
	private static final int MIN_VALUE=Integer.MIN_VALUE+RANGE;
	
	public static final EvaluationValue MAX=new EvaluationValue(MAX_VALUE);
	public static final EvaluationValue MIN=new EvaluationValue(MIN_VALUE);
	
	private int value=0;
	private int depth=0;
	
	public EvaluationValue()
	{
	}
	public EvaluationValue( final int value )
	{
		this.value=value;
	}
	public EvaluationValue( final int value, final int depth )
	{
		this.value=value;
		this.depth=depth;
	}
	public int getValue()
	{
		return value;
	}
	public void setValue( final int value )
	{
		this.value = value;
	}
	public int getDepth()
	{
		return depth;
	}
	public void setDepth(int depth)
	{
		this.depth = depth;
	}
	public void toMax()
	{
		value=MAX_VALUE;
	}
	public void toMin()
	{
		value=MIN_VALUE;
	}
	@Override
	public boolean equals( Object obj )
	{
		if ( this==obj )
			return true;
		if ( obj instanceof EvaluationValue )
			return equals(this, (EvaluationValue) obj);
		return false;
	}
	public EvaluationValue clone()
	{
		return new EvaluationValue(this.value, this.depth);
	}
	public static boolean equals( final EvaluationValue e1, final EvaluationValue e2 )
	{
		final int v1=e1.value;
		final int v2=e2.value;
		return ( v2<=(v1+RANGE) && v2>=(v1-RANGE) );
	}
	public static EvaluationValue max( final EvaluationValue e1, final EvaluationValue e2 )
	{
		final int v1=e1.value;
		final int v2=e2.value;
		if ( v2>(v1+RANGE) )
			return e2;
		return e1;
	}
	public static EvaluationValue min( final EvaluationValue e1, final EvaluationValue e2 )
	{
		final int v1=e1.value;
		final int v2=e2.value;
		if ( v2<(v1-RANGE) )
			return e2;
		return e1;
	}
	public static boolean greaterEqual( final EvaluationValue e1, final EvaluationValue e2 )
	{
		return ( equals(e1, e2) || max(e1, e2)==e1 );
	}
	public static boolean greater( final EvaluationValue e1, final EvaluationValue e2 )
	{
		return ( max(e1, e2)==e1 && !equals(e1, e2) );
	}
}
