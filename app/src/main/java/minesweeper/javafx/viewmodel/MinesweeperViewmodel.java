package minesweeper.javafx.viewmodel;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.util.Duration;
import minesweeper.config.MinesweeperConfig;
import minesweeper.config.MinesweeperListener;
import minesweeper.provider.GameState;
import minesweeper.provider.MinesweeperBoard;
import minesweeper.provider.MinesweeperService;

/**
 * Viewmodel for the Minesweeper game.
 */
public class MinesweeperViewmodel implements MinesweeperListener {
  private static final int MAX_SECONDS = 999;

  private final MinesweeperService service;
  private final ObjectProperty<MinesweeperBoard> board;
  private final ObjectProperty<String> status;
  private final ObjectProperty<GameState> gameState;
  private final IntegerProperty remainingFlags;
  private final IntegerProperty elapsedSeconds;
  private final StringProperty message;
  private final Timeline timer;

  /**
   * Creates a new Minesweeper viewmodel.
   *
   * @param service The Minesweeper service.
   */
  public MinesweeperViewmodel(final MinesweeperService service) {
    super();
    this.service = service;
    this.service.addListener(this);
    this.board = new SimpleObjectProperty<>(service.getBoard());
    this.status = new SimpleObjectProperty<>(service.getStatus());
    this.gameState = new SimpleObjectProperty<>(service.getGameState());
    this.remainingFlags = new SimpleIntegerProperty(service.getRemainingFlags());
    this.elapsedSeconds = new SimpleIntegerProperty(0);
    this.message = new SimpleStringProperty();

    timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
      if (elapsedSeconds.get() < MAX_SECONDS) {
        elapsedSeconds.set(elapsedSeconds.get() + 1);
      }
    }));
    timer.setCycleCount(Animation.INDEFINITE);

    gameState.addListener((observable, oldState, newState) -> onStateChanged(oldState, newState));
    message.set(messageFor(gameState.get()));
  }

  /**
   * Returns the board property.
   *
   * @return The board property.
   */
  public ObjectProperty<MinesweeperBoard> boardProperty() {
    return board;
  }

  /**
   * Returns the status property.
   *
   * @return The status property.
   */
  public ObjectProperty<String> statusProperty() {
    return status;
  }

  public ReadOnlyObjectProperty<GameState> gameStateProperty() {
    return gameState;
  }

  public ReadOnlyIntegerProperty remainingFlagsProperty() {
    return remainingFlags;
  }

  public ReadOnlyIntegerProperty elapsedSecondsProperty() {
    return elapsedSeconds;
  }

  public ReadOnlyStringProperty messageProperty() {
    return message;
  }

  /**
   * Whether the game has ended. Unlike {@link #gameStateProperty()}, which is updated later on the
   * JavaFX thread, this is up to date right after a move.
   *
   * @return true if the game is won or lost.
   */
  public boolean isGameOver() {
    GameState state = service.getGameState();
    return state == GameState.WON || state == GameState.LOST;
  }

  /**
   * Opens a cell.
   *
   * @param row The row of the cell.
   * @param column The column of the cell.
   */
  public void open(int row, int column) {
    service.open(row, column);
  }

  /**
   * Flags a cell.
   *
   * @param row The row of the cell.
   * @param column The column of the cell.
   */
  public void flag(int row, int column) {
    service.flag(row, column);
  }

  /**
   * Starts a new game.
   */
  public void restart() {
    service.reset();
  }

  /**
   * Stops the timer and shows the given time. Used to render a static preview.
   *
   * @param seconds The time to display.
   */
  public void freezeTimer(int seconds) {
    timer.stop();
    elapsedSeconds.set(Math.min(seconds, MAX_SECONDS));
  }

  /**
   * Resets the game.
   */
  @Override
  public void updateBoard(final MinesweeperBoard board) {
    Platform.runLater(() -> {
      this.board.set(this.getNewBoard(board));
      refreshState();
    });
  }

  /**
   * Updates the status.
   *
   * @param status The new status.
   */
  @Override
  public void updateStatus(final String status) {
    Platform.runLater(() -> {
      this.status.set(status);
      refreshState();
    });
  }

  @Override
  public void updateMap(MinesweeperBoard board) {
    // do nothing ...
  }

  private void refreshState() {
    GameState state = service.getGameState();
    gameState.set(state);
    remainingFlags.set(state == GameState.WON ? 0 : service.getRemainingFlags());
  }

  private void onStateChanged(GameState oldState, GameState newState) {
    message.set(messageFor(newState));
    switch (newState) {
      case READY -> {
        timer.stop();
        elapsedSeconds.set(0);
      }
      case RUNNING -> {
        if (oldState != GameState.RUNNING) {
          elapsedSeconds.set(0);
          timer.playFromStart();
        }
      }
      default -> timer.stop();
    }
  }

  private static String messageFor(GameState state) {
    return switch (state) {
      case READY -> MinesweeperConfig.NO_GUESSING_MODE
          ? "Click the green X to start" : "Click any cell to start";
      case RUNNING -> "Right-click or press F to flag";
      case WON -> "Board cleared - well done!";
      case LOST -> "Boom! Press the button to retry";
    };
  }

  /**
   * Returns a new board.
   *
   * @param oldBoard The old board.
   * @return The new board.
   */
  private MinesweeperBoard getNewBoard(MinesweeperBoard oldBoard) {
    MinesweeperBoard newBoard = new MinesweeperBoard();
    for (int i = 0; i < MinesweeperConfig.MAP_SIZE; i++) {
      for (int j = 0; j < MinesweeperConfig.MAP_SIZE; j++) {
        newBoard.setCell(i, j, oldBoard.getCell(i, j));
      }
    }
    return newBoard;
  }
}
