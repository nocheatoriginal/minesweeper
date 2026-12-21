package minesweeper.javafx;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.beans.binding.Bindings;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import minesweeper.config.MinesweeperConfig;
import minesweeper.javafx.viewmodel.MinesweeperViewmodel;
import minesweeper.provider.GameState;
import minesweeper.provider.MinesweeperBoard;
import minesweeper.provider.MinesweeperTile;

/**
 * The Minesweeper board.
 */
public class MinesweeperBoardFx extends VBox implements ChangeListener<MinesweeperBoard> {
  private final MinesweeperCellFx[][] cells;
  private final MinesweeperViewmodel viewModel;
  private final StatusFaceFx face = new StatusFaceFx();
  private final BoardInputFx input;

  /**
   * Creates a new Minesweeper board.
   *
   * @param viewModel The viewmodel.
   */
  public MinesweeperBoardFx(MinesweeperViewmodel viewModel) {
    super();
    this.viewModel = viewModel;
    viewModel.boardProperty().addListener(this);
    MinesweeperBoard internalBoard = viewModel.boardProperty().get();
    cells = new MinesweeperCellFx[MinesweeperConfig.MAP_SIZE][MinesweeperConfig.MAP_SIZE];

    GridPane grid = new GridPane();
    grid.getStyleClass().add("grid");
    for (int i = 0; i < MinesweeperConfig.MAP_SIZE; i++) {
      for (int j = 0; j < MinesweeperConfig.MAP_SIZE; j++) {
        MinesweeperCellFx cell = new MinesweeperCellFx(internalBoard.getCell(i, j), i, j);
        cells[i][j] = cell;
        grid.add(cell, i, j);
      }
    }

    input = new BoardInputFx(grid, cells, viewModel, face::setTense);
    EventHandler<KeyEvent> keyFilter = input::onKeyPressed;
    sceneProperty().addListener((observable, oldScene, newScene) -> {
      if (oldScene != null) {
        oldScene.removeEventFilter(KeyEvent.KEY_PRESSED, keyFilter);
      }
      if (newScene != null) {
        newScene.addEventFilter(KeyEvent.KEY_PRESSED, keyFilter);
      }
    });

    StackPane field = new StackPane(grid);
    field.getStyleClass().addAll("panel", "sunken", "field");

    getChildren().addAll(createHeader(), field, createFooter());
    getStyleClass().add("window");
    setSpacing(12);
    setAlignment(Pos.TOP_CENTER);

    viewModel.gameStateProperty().addListener((observable, oldState, newState) ->
        applyState(newState));
    applyState(viewModel.gameStateProperty().get());
  }

  private HBox createHeader() {
    CounterFx mines = new CounterFx("Mines left");
    mines.valueProperty().bind(viewModel.remainingFlagsProperty());

    CounterFx time = new CounterFx("Seconds");
    time.valueProperty().bind(viewModel.elapsedSecondsProperty());

    Button restart = new Button();
    restart.setGraphic(face);
    restart.getStyleClass().add("restart");
    restart.setFocusTraversable(false);
    restart.setTooltip(new Tooltip("New game (N)"));
    restart.setOnAction(event -> viewModel.restart());

    ToggleButton flagMode = new ToggleButton();
    ImageView flagIcon = new ImageView(MinesweeperTile.FLAG.getSprite());
    flagIcon.setFitWidth(28);
    flagIcon.setFitHeight(28);
    flagMode.setGraphic(flagIcon);
    flagMode.getStyleClass().addAll("restart", "flag-mode");
    flagMode.setFocusTraversable(false);
    flagMode.setTooltip(new Tooltip("Flag mode: left click places flags (M)"));
    flagMode.selectedProperty().bindBidirectional(input.flagModeProperty());

    HBox buttons = new HBox(8, restart, flagMode);
    buttons.setAlignment(Pos.CENTER);

    Region leftSpacer = new Region();
    Region rightSpacer = new Region();
    HBox.setHgrow(leftSpacer, Priority.ALWAYS);
    HBox.setHgrow(rightSpacer, Priority.ALWAYS);

    HBox header = new HBox(mines, leftSpacer, buttons, rightSpacer, time);
    header.getStyleClass().addAll("panel", "sunken", "header");
    header.setAlignment(Pos.CENTER);
    return header;
  }

  private Label createFooter() {
    Label hint = new Label();
    hint.textProperty().bind(Bindings.createStringBinding(() ->
            input.flagModeProperty().get()
                && viewModel.gameStateProperty().get() == GameState.RUNNING
                ? "Flag mode: click to place a flag" : viewModel.messageProperty().get(),
        input.flagModeProperty(), viewModel.gameStateProperty(), viewModel.messageProperty()));
    hint.setFont(MinesweeperConfig.smallFont());
    hint.getStyleClass().add("hint");
    hint.setMaxWidth(Double.MAX_VALUE);
    hint.setAlignment(Pos.CENTER);
    return hint;
  }

  private void applyState(GameState state) {
    face.setState(state);
    getStyleClass().removeAll("won", "lost");
    if (state == GameState.WON) {
      getStyleClass().add("won");
    } else if (state == GameState.LOST) {
      getStyleClass().add("lost");
    }
  }

  /**
   * Called when the value of an {@link ObservableValue} changes.
   *
   * @param observable The {@code ObservableValue} which value changed
   * @param oldValue   The old value
   * @param newValue   The new value
   */
  @Override
  public void changed(final ObservableValue<? extends MinesweeperBoard> observable,
                      final MinesweeperBoard oldValue, final MinesweeperBoard newValue) {
    if (Platform.isFxApplicationThread()) {
      updateBoard(newValue);
    } else {
      Platform.runLater(() -> updateBoard(newValue));
    }
  }

  /**
   * Update the cells.
   *
   * @param newBoard MinesweeperBoard
   */
  private void updateBoard(final MinesweeperBoard newBoard) {
    for (int column = 0; column < newBoard.getSize(); column++) {
      for (int row = 0; row < newBoard.getSize(); row++) {
        MinesweeperTile tile = newBoard.getCell(row, column);
        cells[row][column].setCell(tile);
      }
    }
  }
}
