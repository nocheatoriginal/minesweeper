package minesweeper.javafx;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import minesweeper.config.MinesweeperConfig;
import minesweeper.config.MinesweeperListener;
import minesweeper.provider.MinesweeperBoard;
import minesweeper.provider.MinesweeperService;
import minesweeper.provider.MinesweeperTile;

/**
 * The Minesweeper debug window.
 */
public class MinesweeperDebugFx extends StackPane implements MinesweeperListener {
  private MinesweeperCellFx[][] cells;
  private MinesweeperService service;
  private HBox topbar;

  /**
   * Creates a new Minesweeper debug window.
   *
   * @param service The Minesweeper service.
   */
  public MinesweeperDebugFx(final MinesweeperService service) {
    super();
    service.addListener(this);
    this.service = service;

    GridPane grid = new GridPane();
    grid.getStyleClass().add("grid");
    // The solution is read-only, so no hover effect or hand cursor.
    grid.setMouseTransparent(true);
    this.cells = new MinesweeperCellFx[MinesweeperConfig.MAP_SIZE][MinesweeperConfig.MAP_SIZE];
    MinesweeperBoard internalBoard = service.getMap();

    for (int i = 0; i < MinesweeperConfig.MAP_SIZE; i++) {
      for (int j = 0; j < MinesweeperConfig.MAP_SIZE; j++) {
        cells[i][j] = new MinesweeperCellFx(internalBoard.getCell(i, j), i, j);
        grid.add(cells[i][j], i, j);
      }
    }

    Platform.runLater(() -> {
      updateMap(internalBoard);
    });

    initTopbar();
    StackPane field = new StackPane(grid);
    field.getStyleClass().add("field");
    VBox screen = new VBox(12, topbar, field, createFooter());
    screen.setAlignment(Pos.TOP_CENTER);
    screen.getStyleClass().add("window");
    this.getChildren().addAll(screen);
    this.setPadding(new Insets(20));
  }

  private void initTopbar() {
    Label title = new Label("DEBUG");
    title.setFont(MinesweeperConfig.FONT);
    title.getStyleClass().add("hint");

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    CounterFx mines = new CounterFx("Mines");
    mines.valueProperty().set(MinesweeperConfig.BOMB_COUNT);

    topbar = new HBox(title, spacer, mines);
    topbar.getStyleClass().add("header");
    topbar.setAlignment(Pos.CENTER_LEFT);
  }

  private Label createFooter() {
    Label hint = new Label("Solution of the current board");
    hint.setFont(MinesweeperConfig.smallFont());
    hint.getStyleClass().add("hint");
    return hint;
  }

  /**
   * Update the cells.
   *
   * @param newBoard MinesweeperBoard
   */
  public void updateMap(MinesweeperBoard newBoard) {
    newBoard = service.getMap();
    for (int column = 0; column < newBoard.getSize(); column++) {
      for (int row = 0; row < newBoard.getSize(); row++) {
        MinesweeperTile tile = newBoard.getCell(row, column);
        cells[row][column].setCell(tile);
      }
    }
  }

  public void updateBoard(MinesweeperBoard board) {
    // do nothing ...
  }

  public void updateStatus(String status) {
    // do nothing ...
  }
}
