/**
 * 
 */
package it.unical.mat.chesscake.gui.application;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import it.unical.mat.chesscake.core.objects.PiecesColor;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @author Agostino
 *
 */
public class MatchConfigWindow implements Initializable, Window
{
	@FXML
	private Slider humanPlayerSwitch;
	
	@FXML
	private Button btnPlay;
	
	private static Stage stage=null;
	private static boolean playPressed=false;
	private static PiecesColor humanColor=null;
	
	public MatchConfigWindow()
	{
		
	}
	
	@Override
	public void onCreate()
	{
		try
		{
			Parent root=FXMLLoader.load(getClass().getResource( Resources.MATCH_CONFIG_WINDOW_NAME ));
			
			stage=new Stage();
	
			stage.setScene( new Scene(root) );
			stage.initModality( Modality.APPLICATION_MODAL );
			
			stage.setTitle( Config.MATCH_CONFIG_WINDOW_TITLE );
			stage.setMaximized(false);
			stage.setResizable(false);
			stage.centerOnScreen();
			
			playPressed=false;
			
		} catch (IOException e)
		{
			e.printStackTrace();
		}
	}
	
	@Override
	public void initialize(URL location, ResourceBundle resources)
	{
		
	}
	
	@Override
	public void show()
	{
		playPressed=false;
		stage.showAndWait();
	}
	
	public void onPlay()
	{
		humanColor= ( humanPlayerSwitch.getValue()==1.0f ) 
				? PiecesColor.WHITE 
				: PiecesColor.BLACK;
		playPressed=true;
		stage.close();
	}
	
	public void onCancel()
	{
		playPressed=false;
		stage.close();
	}
	
	public static boolean playPressed()
	{
		return playPressed;
	}
	
	public static PiecesColor getHumanColor()
	{
		return humanColor;
	}


}
