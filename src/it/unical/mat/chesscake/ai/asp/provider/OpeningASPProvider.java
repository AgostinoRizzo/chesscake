/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.provider;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.Stack;

import it.unical.mat.chesscake.ai.asp.lang.ASPResources;
import it.unical.mat.chesscake.ai.asp.lang.OpeningMoveFact;
import it.unical.mat.chesscake.core.gameplay.Play;
import it.unical.mat.chesscake.core.objects.Move;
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
public class OpeningASPProvider extends AbstractASPProvider
{
	private static final String OPTION = "-silent -filter=openingMove";
	private static InputProgram inputProgram=null;
	private static Random random=null;
	
	private Stack< Play > history=null;
	private Move solution=null;
	
	static
	{
		inputProgram=new InputProgram( getEncodings( ASPResources.ASP_OPENING_ENCODING_PATH ) );
		random=new Random();
	}
	
	public OpeningASPProvider( final Stack< Play > history )
	{
		this.history=history;
	}

	@Override
	public void solve()
	{
		handler.removeAll();
		handler.addProgram( inputProgram );
		handler.addProgram( new InputProgram( getMovesHistoryFacts(history)) );
		
		handler.addOption( new OptionDescriptor( OPTION ) );
		
		solution=null;
		reasoningStatements.clear();
		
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
				List< OpeningMoveFact > openingMoves=new ArrayList<>();
				for( final Object obj : atoms )
					if ( obj instanceof OpeningMoveFact )
						openingMoves.add( (OpeningMoveFact) obj );
				
				if ( !openingMoves.isEmpty() )
				{
					final OpeningMoveFact openingMove= openingMoves.get( random.nextInt(openingMoves.size()) );
					
					reasoningStatements.add( openingMove );
					
					final Square from=new Square( openingMove.getRowfrom()-1, openingMove.getColfrom()-1 );
					final Square to=  new Square( openingMove.getRowTo()-1, openingMove.getColTo()-1 );
					
					solution=new Move( from, to );
				}
			}
		} catch ( Exception e)
		{
			e.printStackTrace();
		}
	}
	
	public Move getSolution()
	{
		return solution;
	}
	
	private static String getMovesHistoryFacts( final Stack< Play > history )
	{
		StringBuilder facts=new StringBuilder();
		Move move;
		int turnCount=1;
		
		for ( Iterator<Play> it = history.iterator(); it.hasNext(); ++turnCount )
		{
			move = it.next().getMove();
			facts.append( "move("+ turnCount +", "+ 
						   (move.getFrom().getRow()+1) +", "+ (move.getFrom().getCol()+1) +", "+
						   (move.getTo().getRow()+1) +", "+ (move.getTo().getCol()+1) +").\n" );
		}
		
		return facts.toString();
	}

}
