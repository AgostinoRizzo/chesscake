/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.lang;

import java.util.HashMap;
import java.util.Iterator;

/**
 * @author Agostino
 *
 */
public class LevelWeightStack extends HashMap< Integer, Integer >
{	
	public static final LevelWeightStack NULL_STACK=new LevelWeightStack();
	public static final LevelWeightStack MIN_STACK=new LevelWeightStack( Integer.MAX_VALUE );
	public static final LevelWeightStack MAX_STACK=new LevelWeightStack( 0 );
	
	private static final long serialVersionUID = 1L;
	
	private boolean range=false;
	
	public LevelWeightStack()
	{
		initAllLevels( Integer.MAX_VALUE );
	}
	
	public LevelWeightStack( final LevelWeightStack stack )
	{
		for ( Integer k : stack.keySet() )
			this.put( k.intValue(),  stack.get(k).intValue() );
	}
	
	public LevelWeightStack( final int weights )
	{
		initAllLevels(weights);
	}
	
	@Override
	public Integer put(Integer key, Integer value)
	{
		if ( key<=ASPConfig.MAX_LEVEL )
			return super.put(key, value);
		return null;
	}
	
	public int getMaxLevel()
	{
		int maxLevel=0;
		
		for ( Integer k : keySet() )
			if ( k>maxLevel )
				maxLevel=k;
		
		return maxLevel;
	}
	
	public LevelWeightStack cloneStack()
	{
		return new LevelWeightStack( this );
	}
	
	public void initAllLevels( final int weights )
	{
		for( int i=1; i<=ASPConfig.MAX_LEVEL; ++i )
			this.put( i, weights );
	}
	
	@Override
	public boolean equals( Object obj )
	{
		if ( obj instanceof LevelWeightStack )
		{
			LevelWeightStack other=(LevelWeightStack) obj;
			
			int maxLevel=Math.max( this.getMaxLevel(), other.getMaxLevel() );
			int wThis, wOther;
			
			for( ; maxLevel>=1; --maxLevel )
			{
				wThis = ( this.containsKey(maxLevel) )  ? this.get(maxLevel)  : 0;
				wOther= ( other.containsKey(maxLevel) ) ? other.get(maxLevel) : 0;
				
				if ( range )
				{	
					int r=0;
					if ( maxLevel==ASPConfig.DEFENSE_LEVEL || 
						 maxLevel==ASPConfig.ATTACK_LEVEL )
						r= (maxLevel==ASPConfig.DEFENSE_LEVEL) ? 1 : 2;
						//r=4;//((int)(ASPConfig.LOWER_BOUNDS_USAGE[maxLevel-1]*(float)ASPConfig.MAX_LEVELS_WEIGHTS[maxLevel-1]));
					else if ( maxLevel<=2 )
						r=10;
					if ( wOther>(wThis+r) || wOther<(wThis-r) )
						return false;
				}
				else
				{
					if ( wThis!=wOther )
						return false;
				}
			}
			
			return true;
		}
		
		return false;
	}
	
	public boolean gratherEqual( final LevelWeightStack other )
	{
		int maxLevel=Math.max( this.getMaxLevel(), other.getMaxLevel() );
		int wThis, wOther;
		
		for( ; maxLevel>=1; --maxLevel )
		{
			wThis = ( this.containsKey(maxLevel) )  ? this.get(maxLevel)  : 0;
			wOther= ( other.containsKey(maxLevel) ) ? other.get(maxLevel) : 0;
			
			if ( wThis<wOther )
				return true;
			else if ( wThis>wOther )
				return false;
		}
		
		return true;
	}
	
	public boolean grather( final LevelWeightStack other )
	{
		int maxLevel=Math.max( this.getMaxLevel(), other.getMaxLevel() );
		int wThis, wOther;
		
		for( ; maxLevel>=1; --maxLevel )
		{
			wThis = ( this.containsKey(maxLevel) )  ? this.get(maxLevel)  : 0;
			wOther= ( other.containsKey(maxLevel) ) ? other.get(maxLevel) : 0;
			
			if ( wThis<wOther )
				return true;
			if ( wThis>wOther )
				return false;
		}
		
		return false;
	}
	
	public LevelWeightStack simplify()
	{
		int k, w;
		
		for ( Iterator<Integer> it = keySet().iterator(); it.hasNext();)
		{
			k=it.next();
			w=get(k);
			if ( w<=((int)(ASPConfig.LOWER_BOUNDS_USAGE[k-1]*(float)ASPConfig.MAX_LEVELS_WEIGHTS[k-1])) )
				it.remove();
			
		}
		
		return this;
	}
	
	public void setRange( final boolean range )
	{
		this.range=range;
	}
	
	public static final LevelWeightStack min( final LevelWeightStack s1, final LevelWeightStack s2 )
	{
		if ( s1==null )
			return s2;
		if ( s2==null )
			return s1;
		
		int maxLevel=Math.max( s1.getMaxLevel(), s2.getMaxLevel() );
		int w1, w2;
		
		for( ; maxLevel>=1; --maxLevel )
		{
			w1= ( s1.containsKey(maxLevel) ) ? s1.get(maxLevel) : 0;
			w2= ( s2.containsKey(maxLevel) ) ? s2.get(maxLevel) : 0;
			
			if ( w1>w2 )
				return s1;
			if ( w2>w1 )
				return s2;
		}
		
		return s1;
	}
	
	public static final LevelWeightStack max( final LevelWeightStack s1, final LevelWeightStack s2 )
	{
		return ( min(s1,s2)==s1 ) ? s2 : s1;
	}
}
