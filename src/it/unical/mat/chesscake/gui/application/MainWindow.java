/**
 * 
 */
package it.unical.mat.chesscake.gui.application;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.Stack;

import it.unical.mat.chesscake.ai.asp.agent.ASPGreedyChessAgent;
import it.unical.mat.chesscake.ai.asp.agent.AgentCallback;
import it.unical.mat.chesscake.ai.asp.lang.ForkTacticFact;
import it.unical.mat.chesscake.ai.asp.lang.OverloadTacticFact;
import it.unical.mat.chesscake.ai.asp.search.SearchConfigs;
import it.unical.mat.chesscake.core.gameplay.Match;
import it.unical.mat.chesscake.core.gameplay.MatchConfig;
import it.unical.mat.chesscake.core.gameplay.MatchType;
import it.unical.mat.chesscake.core.gameplay.Play;
import it.unical.mat.chesscake.core.gameplay.PlayerType;
import it.unical.mat.chesscake.core.gameplay.ReasoningStatement;
import it.unical.mat.chesscake.core.objects.Move;
import it.unical.mat.chesscake.core.objects.PiecesColor;
import it.unical.mat.chesscake.core.objects.Square;
import it.unical.mat.chesscake.gui.graphics.GraphicalChessboard;
import it.unical.mat.chesscake.gui.graphics.Hightlight;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.chart.XYChart.Series;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Slider;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.util.Pair;

/**
 * @author Agostino
 *
 */
public class MainWindow extends Application implements Initializable, Window, AgentCallback
{
	@FXML
	private Canvas chessboardCanvas;
	@FXML
	private ListView< String > lstwMatchHistoryFxml;
	@FXML
	private ListView< String > lstwReasoningStatementsFxml;
	
	@FXML
	private CheckBox cbFindSafeMoves;
	@FXML
	private CheckBox cbDeepSearchReduction;
	@FXML
	private CheckBox cbOptimizedMatchDeepSearch;
	@FXML
	private CheckBox cbSafeMovesPruning;
	@FXML
	private CheckBox cbGreedyMovesPruning;
	@FXML
	private Slider sldSafeMovesSearchDepth;
	@FXML
	private Slider sldMatchcSearchDepth;
	
	@FXML
	private Label lblSafeMovesStaticEvaluations;
	@FXML
	private Label lblSafeMoves;
	@FXML
	private Label lblSafeMovesReachableScore;
	@FXML
	private Label lblSafeMovesCheckmate;
	
	@FXML
	private AreaChart< String, Number > chrtPersonalities;
	@FXML
	private CategoryAxis xAxis;
	@FXML
	private NumberAxis yAxis;
	@FXML
	private Slider sldAttack;
	@FXML
	private Slider sldTactic;
	@FXML
	private Slider sldStrategy;
	
	Series<String, Number> attackSeries=new XYChart.Series<>();
	Series<String, Number> tacticSeries=new XYChart.Series<>();
	Series<String, Number> strategySeries=new XYChart.Series<>();
	
	
	private GraphicalChessboard graphicalChessboard=null;
	private boolean chessboardEnabled=false;
	
	private Parent root=null;
	private Stage stage=null;
	
	private static ListView< String > lstwMatchHistory;
	private static ObservableList< String > history=
			FXCollections.observableArrayList();
	
	private static ListView< String > lstwReasoningStatements;
	private static ObservableList< String > reasoningStatements=
			FXCollections.observableArrayList();
	
	private MatchAssistant matchAssistant=null;
	
	public static void main(String[] args) 
	{
		launch(args);
	}
	
	public MainWindow()
	{
		
	}
	
	@Override
	public void start(Stage primaryStage) {
		this.stage=primaryStage;
		onCreate();
		show();
	}
	
	@Override
	public void onCreate()
	{
		try {
			root = FXMLLoader.load(getClass().getResource( Resources.MAIN_WINDOW_NAME ));
			
			stage.setTitle( Config.MAIN_WINDOW_TITLE );
			stage.setScene(new Scene(root));
			stage.setMaximized(true);
			
			lstwMatchHistory.setItems(history);
			lstwReasoningStatements.setItems(reasoningStatements);
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public void initialize( URL location, ResourceBundle resources )
	{
		Resources.load();
		lstwMatchHistory=lstwMatchHistoryFxml;
		lstwReasoningStatements=lstwReasoningStatementsFxml;
		initAiPersonalitiesChart();
		graphicalChessboard=new GraphicalChessboard( chessboardCanvas );
		graphicalChessboard.init();
		graphicalChessboard.draw();
	}
	
	@Override
	public void show()
	{
		stage.show();
		root.requestFocus();
	}
	
	public void onNewHumanVsHumanMatch()
	{
		Match.getInstance().onNewMatch
			( new MatchConfig( PlayerType.HUMAN, PlayerType.HUMAN) );
		graphicalChessboard.init();
		graphicalChessboard.draw();
		chessboardEnabled=true;
	}
	
	public void onNewHumanVsMachineMatch()
	{
		MatchConfigWindow w=new MatchConfigWindow();
		w.onCreate();
		w.show();
		
		if ( MatchConfigWindow.playPressed() )
		{
			PlayerType whitePlayer=null;
			PlayerType blackPlayer=null;
			
			if ( MatchConfigWindow.getHumanColor()==PiecesColor.WHITE )
			{
				whitePlayer=PlayerType.HUMAN;
				blackPlayer=PlayerType.MACHINE;
			}
			else
			{
				whitePlayer=PlayerType.MACHINE;
				blackPlayer=PlayerType.HUMAN;
			}
			
			Match.getInstance().onNewMatch
				( new MatchConfig(whitePlayer, blackPlayer) );
			graphicalChessboard.init();
			graphicalChessboard.draw();
			
			if ( Match.getInstance().ASPAgentTurn() )
			{
				chessboardEnabled=false;
				updateAiSearchConfigs();
				Match.getInstance().ASPAgentPlay( this );
			}
			else
				chessboardEnabled=true;
		}
	}
	
	public void onNewMachineVsMachineMatch()
	{
		Match.getInstance().onNewMatch
			( new MatchConfig(PlayerType.MACHINE, PlayerType.MACHINE) );
		graphicalChessboard.init();
		graphicalChessboard.draw();
		
		matchAssistant=new MatchAssistant( this );
		matchAssistant.start();
		
		if ( Match.getInstance().ASPAgentTurn() )
		{
			chessboardEnabled=false;
			updateAiSearchConfigs();
			matchAssistant.nextPlay();
			//Match.getInstance().ASPAgentPlay( this );
		}
		else
			chessboardEnabled=true;
	}
	
	public void onChessboardFlip()
	{
		graphicalChessboard.flip();
	}
	
	@FXML
	public void onMousePressed( MouseEvent event )
	{
		if ( !chessboardEnabled )
			return;
		
		Pair< Integer, Integer > indices=
				getIndicesFromMouseCoords( event.getX(), event.getY() );
		if ( indices==null )
			return;
		//System.out.println("ROW: "+indices.getKey());
		//System.out.println("COL: "+indices.getValue());
		
		if ( !graphicalChessboard.animationsRunning() )
			graphicalChessboard.onPieceSelected( indices.getKey(), indices.getValue() );
	}
	
	@FXML
	public void onMouseReleased( MouseEvent event )
	{
		if ( !chessboardEnabled )
			return;
		
		Pair< Integer, Integer > indices=
				getIndicesFromMouseCoords( event.getX(), event.getY() );
		if ( indices==null )
			return;
		
		if ( graphicalChessboard.onPieceDropped( indices.getKey(), indices.getValue() ) )
		{
			updateListViewHistory();
			
			//final Move rm=Match.getInstance().applyRandomMove();
			
			if ( Match.getInstance().ASPAgentTurn() )
			{
				chessboardEnabled=false;
				
				final PiecesColor agentColor=Match.getInstance().getTurn();
				final double[] aiStyleFactors= { sldAttack.getValue(), sldTactic.getValue(), sldStrategy.getValue() };
				
				updateAiSearchConfigs();
				Match.getInstance().setAgentStyleFactors(agentColor, aiStyleFactors);
				Match.getInstance().ASPAgentPlay( this );
			}
		}
	}
	
	@FXML
	public void onMouseMoved( MouseEvent event )
	{
		graphicalChessboard.onPieceMoved( event.getX(), event.getY() );
	}
	
	@FXML
	public void onKeyPressed( KeyEvent event )
	{
		if ( event.isControlDown() )
		{
			switch ( event.getCode() )
			{
			case Z:
				onUndo();
				break;
			case Y:
				onRedo();
				break;
			default:
				break;
			}
		}
		else if ( event.getCode()==KeyCode.SPACE )
			nextPlay();
			
	}
	
	@FXML
	public void onReasoningStatementsLstClick()
	{
		final int i=lstwReasoningStatements.getSelectionModel().getSelectedIndex();
		System.out.println("Selected index: "+i);
		if ( i>=0 )
		{
			ReasoningStatement statement=Match.getInstance().getReasoningStatements().get(i);
			if ( statement instanceof ForkTacticFact )
				highlightForkTactic((ForkTacticFact) statement);
			else if ( statement instanceof OverloadTacticFact )
				highlightOverloadTactic((OverloadTacticFact) statement);
		}
	}
	
	public void onUndo()
	{
		Match.getInstance().undo();
		graphicalChessboard.deselectAllSquares();
		graphicalChessboard.draw();
		updateListViewHistory();
	}
	
	public void onRedo()
	{
		Match.getInstance().redo();
		graphicalChessboard.deselectAllSquares();
		graphicalChessboard.draw();
		updateListViewHistory();
	}
	
	public void onSuggestion()
	{
		Match match=Match.getInstance();
		
		if ( match.getMatchType()==MatchType.MACHINE_VS_MACHINE )
			return;
		
		ASPGreedyChessAgent agent= new ASPGreedyChessAgent( match.getChessboard(), match.getTurn() );
		agent.setHistory(match.getHistory());
		final Move suggestedMove=agent.solve();
		
		final Square from=suggestedMove.getFrom();
		final Square to=suggestedMove.getTo();
		
		graphicalChessboard.deselectAllSquares();
		graphicalChessboard.highlightSquare( from.getRow(), from.getCol(), Hightlight.PURPLE );
		graphicalChessboard.highlightSquare( to.getRow(), to.getCol(), Hightlight.PURPLE );
	}
	
	@Override
	public void onAgentPlay(Move m)
	{
		if ( m!=null )
		{
			graphicalChessboard.highlightMove(m);
			
			final Square from=m.getFrom();
			final Square to=m.getTo();
			
			graphicalChessboard.getSquare( to.getRow(), to.getCol() ).
					initNewMovementAnimation( new Square( from.getRow(), from.getCol() ), 
											  new Square( to.getRow(), to.getCol() ) );
			graphicalChessboard.draw();
			
			updateListViewReasoningStatements();
			updateControlsValues();
			
			if ( Match.getInstance().ASPAgentTurn() )
			{
				chessboardEnabled=false;
				updateAiSearchConfigs();
				if ( Match.getInstance().getMatchType()!=MatchType.MACHINE_VS_MACHINE )
					Match.getInstance().ASPAgentPlay( this );
				else
					matchAssistant.nextPlay();
			}
			else
				chessboardEnabled=true;
		}
	}
	
	@Override
	public void aquireLock()
	{
		//lock.lock();
	}
	
	@Override
	public void releaseLock()
	{
		//lock.unlock();
	}
	
	public void waitAnimationsComplete()
	{
		graphicalChessboard.waitAnimationsComplete();
	}
	
	private void updateListViewHistory()
	{
		final Stack< Play > playsStack=Match.getInstance().getHistory();
		
		history.clear();
		for( int i=0; i<playsStack.size(); ++i )
			history.add( Integer.toString( (i/2)+1 )+".   "+playsStack.get(i).toString() );
		
		if ( !playsStack.isEmpty() )
			lstwMatchHistory.scrollTo( history.size()-1 );
	}
	
	private void updateAiSearchConfigs()
	{
		SearchConfigs.FIND_SAFE_MOVES=cbFindSafeMoves.isSelected();
		SearchConfigs.DEEP_SEARCH_REDUCTION=cbDeepSearchReduction.isSelected();
		SearchConfigs.SAFE_MOVES_SEARCH_DEPTH=(int) sldSafeMovesSearchDepth.getValue();
		
		SearchConfigs.OPTIMIZED_MATCH_DEEP_SEARCH=cbOptimizedMatchDeepSearch.isSelected();
		SearchConfigs.SAFE_MOVES_PRUNING=cbSafeMovesPruning.isSelected();
		SearchConfigs.GREEDY_MOVES_PRUNING=cbGreedyMovesPruning.isSelected();
		SearchConfigs.MATCH_SEARCH_DEPTH=(int) sldMatchcSearchDepth.getValue();
		
		SearchConfigs.ATTACK_LEVEL=(int) sldAttack.getValue();
		SearchConfigs.TACTIC_LEVEL=(int) sldTactic.getValue();
		SearchConfigs.STRATEGY_LEVEL=(int) sldStrategy.getValue();
	}
	
	private void updateListViewReasoningStatements()
	{
		Platform.runLater( new Runnable()
		{
			@Override
			public void run()
			{
				reasoningStatements.clear();
				for ( ReasoningStatement statement : Match.getInstance().getReasoningStatements() )
					reasoningStatements.add( statement.getDescription() );
				if ( !reasoningStatements.isEmpty() )
					lstwReasoningStatements.scrollTo( reasoningStatements.size()-1 );
			}
		});
	}
	
	private void updateControlsValues()
	{
		Platform.runLater( new Runnable()
		{
			@Override
			public void run()
			{
				lblSafeMovesStaticEvaluations.setText( SearchConfigs.SAFE_MOVES_STATIC_EVALUATIONS );
				lblSafeMoves.setText( SearchConfigs.SAFE_MOVES_COUNT );
				lblSafeMovesReachableScore.setText( SearchConfigs.SAFE_MOVES_REACHABLE_SCORE );
				lblSafeMovesCheckmate.setText( SearchConfigs.SAFE_MOVES_CHECKMATE );
				
				attackSeries.getData().add( new XYChart.Data<String, Number>( Integer.toString(attackSeries.getData().size()), (int) sldAttack.getValue()) );
				tacticSeries.getData().add( new XYChart.Data<String, Number>( Integer.toString(tacticSeries.getData().size()), (int) sldTactic.getValue()) );
				strategySeries.getData().add( new XYChart.Data<String, Number>( Integer.toString(strategySeries.getData().size()), (int) sldStrategy.getValue()) );
			}
		});
	}
	
	private void highlightForkTactic( final ForkTacticFact forkTactic )
	{
		if ( !graphicalChessboard.animationsRunning() )
		{
			graphicalChessboard.deselectAllSquares();
			graphicalChessboard.highlightSquare( forkTactic.getRowSubject()-1, forkTactic.getColSubject()-1, Hightlight.PURPLE );
			graphicalChessboard.highlightSquare( forkTactic.getRow1()-1, forkTactic.getCol1()-1, Hightlight.RED );
			graphicalChessboard.highlightSquare( forkTactic.getRow2()-1, forkTactic.getCol2()-1, Hightlight.RED );
		}
	}
	
	private void highlightOverloadTactic( final OverloadTacticFact overloadTactic )
	{
		if ( !graphicalChessboard.animationsRunning() )
		{
			graphicalChessboard.deselectAllSquares();
			graphicalChessboard.highlightSquare( overloadTactic.getRowSubject()-1, overloadTactic.getColSubject()-1, Hightlight.PURPLE );
			graphicalChessboard.highlightSquare( overloadTactic.getRow1()-1, overloadTactic.getCol1()-1, Hightlight.RED );
			graphicalChessboard.highlightSquare( overloadTactic.getRow2()-1, overloadTactic.getCol2()-1, Hightlight.RED );
		}
	}
	
	private void initAiPersonalitiesChart()
	{
		attackSeries.getData().clear();
		tacticSeries.getData().clear();
		strategySeries.getData().clear();
		chrtPersonalities.getData().clear();
		
		attackSeries.setName("Attack");
		attackSeries.getData().add( new XYChart.Data<String, Number>( Integer.toString(attackSeries.getData().size()), (int) sldAttack.getValue()) );
		
		tacticSeries.setName("Tactic");
		tacticSeries.getData().add( new XYChart.Data<String, Number>( Integer.toString(tacticSeries.getData().size()), (int) sldTactic.getValue()) );
		
		strategySeries.setName("Strategy");
		strategySeries.getData().add( new XYChart.Data<String, Number>( Integer.toString(strategySeries.getData().size()), (int) sldStrategy.getValue()) );
		
		chrtPersonalities.getData().add(attackSeries);
		chrtPersonalities.getData().add(tacticSeries);
		chrtPersonalities.getData().add(strategySeries);
	}
	
	private void nextPlay()
	{
		matchAssistant.nextPlay();
	}
	
	private Pair< Integer, Integer > getIndicesFromMouseCoords( final double xMouse, final double yMouse )
	{
		final double x=xMouse-DrawingConfig.CHESSBOARD_MARGIN;
		final double y=yMouse-DrawingConfig.CHESSBOARD_MARGIN;
		
		if ( x>=DrawingConfig.CHESSBOARD_SIZE ||
			 y>=DrawingConfig.CHESSBOARD_SIZE ||
			 x<=0.0f || y<=0.0f )
			return null;
		
		final int r=((int)y)/DrawingConfig.CHESSBOARD_SQUARE_SIZE;
		final int c=((int)x)/DrawingConfig.CHESSBOARD_SQUARE_SIZE;
		
		return new Pair<Integer, Integer>( r, c );
	}

}
