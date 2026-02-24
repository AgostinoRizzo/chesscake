/**
 * 
 */
package it.unical.mat.chesscake.gui.animation;


/**
 * @author Agostino
 *
 */
public class IndexAnimation extends AbstractAnimation
{
	private int index;
	private int lower_bound;
	private int upper_bound;
	private int index_update;
	private int dt_acc;
	private int dt_update;
	private boolean enabled;
	
	public IndexAnimation( AnimationManager manager,
						   Animatable animatable,
						   final int _dt_update, 
						   final int _index_update )
	{
		super( manager, animatable );
		
		this.index=0;
		this.lower_bound=0;
		this.upper_bound=0;
		this.index_update=_index_update;
		this.dt_acc=0;
		this.dt_update=_dt_update;
		this.enabled=false;
	}
	
	public IndexAnimation( AnimationManager manager, 
						   Animatable animatable,
						   final int _dt_update, 
						   final int _lower_bound, 
						   final int _upper_bound, 
						   final int _index_update )
	{
		super( manager, animatable );
		
		this.index=_lower_bound;
		this.lower_bound=_lower_bound;
		this.upper_bound=_upper_bound;
		this.index_update=_index_update;
		this.dt_acc=0;
		this.dt_update=_dt_update;
		this.enabled=false;
	}
	
	public void setLowerBound( final int l )
	{
		enabled=false;
		this.lower_bound=l;
	}
	
	public void setUpperBound( final int u )
	{
		enabled=false;
		this.upper_bound=u;
	}
	
	public int getIndex()
	{
		return index;
	}
	
	@Override
	public void start()
	{
		index=lower_bound;
		dt_acc=0;
		enabled=true;
		onStart();
	}

	@Override
	public void update(int dt)
	{
		if ( !enabled )
			return;
		
		dt_acc+=dt;
		if ( dt_acc<dt_update )
			return;
		
		final boolean positive_update=(lower_bound<=upper_bound);
		int incr= (positive_update) ? Math.abs(index_update)
									: -Math.abs(index_update);
		index+=incr;
		if ( (index>upper_bound&&positive_update) ||
			 (index<upper_bound&&!positive_update) )
		{
			index=upper_bound;
			enabled=false;
			onFinish();
		}
			
		super.update(dt);
		dt_acc=0;
	}

	@Override
	public boolean enabled()
	{
		return enabled;
	}

}
