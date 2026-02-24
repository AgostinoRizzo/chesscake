/**
 * 
 */
package it.unical.mat.chesscake.ai.asp.provider;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import it.unical.mat.chesscake.ai.asp.lang.ASPChooseBoardFact;
import it.unical.mat.chesscake.ai.asp.lang.ASPChooseMoveFact;
import it.unical.mat.chesscake.ai.asp.lang.ASPEvaluationFact;
import it.unical.mat.chesscake.ai.asp.lang.ASPReduceMoveFact;
import it.unical.mat.chesscake.ai.asp.lang.ASPResources;
import it.unical.mat.chesscake.ai.asp.lang.BestChessboardConfigFact;
import it.unical.mat.chesscake.ai.asp.lang.ForkTacticFact;
import it.unical.mat.chesscake.ai.asp.lang.OpeningMoveFact;
import it.unical.mat.chesscake.ai.asp.lang.OverloadTacticFact;
import it.unical.mat.chesscake.core.gameplay.ReasoningStatement;
import it.unical.mat.embasp.base.Handler;
import it.unical.mat.embasp.languages.IllegalAnnotationException;
import it.unical.mat.embasp.languages.ObjectNotValidException;
import it.unical.mat.embasp.languages.asp.ASPMapper;
import it.unical.mat.embasp.platforms.desktop.DesktopHandler;
import it.unical.mat.embasp.specializations.dlv.desktop.DLVDesktopService;

/**
 * @author Agostino
 *
 */
public abstract class AbstractASPProvider implements ASPProvider
{
	protected static Handler handler=null;
	
	protected List< ReasoningStatement > reasoningStatements=new ArrayList<>();
	
	static
	{
		handler=new DesktopHandler
				( new DLVDesktopService(ASPResources.ASP_EXE_PATH) );
		try
		{
			ASPMapper.getInstance().registerClass( OpeningMoveFact.class );
			ASPMapper.getInstance().registerClass( BestChessboardConfigFact.class );
			ASPMapper.getInstance().registerClass( ForkTacticFact.class );
			ASPMapper.getInstance().registerClass( OverloadTacticFact.class );
			ASPMapper.getInstance().registerClass( ASPEvaluationFact.class );
			ASPMapper.getInstance().registerClass( ASPChooseBoardFact.class );
			ASPMapper.getInstance().registerClass( ASPChooseMoveFact.class );
			ASPMapper.getInstance().registerClass( ASPReduceMoveFact.class );
		} catch (ObjectNotValidException | IllegalAnnotationException e)
		{
			e.printStackTrace();
		}
	}
	
	public List<ReasoningStatement> getReasoningStatements()
	{
		return reasoningStatements;
	}
	
	protected static String getEncodings( final String encodingResource ) 
	{
		BufferedReader reader;
		StringBuilder builder = new StringBuilder();
		try {
			reader = new BufferedReader(new FileReader(encodingResource));
			String line = "";
			while ((line = reader.readLine()) != null) 
			{
				builder.append(line);
				builder.append("\n");
			}
		} catch (IOException e) 
		{
			e.printStackTrace();
		}
		return builder.toString();
	}

}
