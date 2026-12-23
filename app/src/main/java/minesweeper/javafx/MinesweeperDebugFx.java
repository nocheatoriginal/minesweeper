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
import javafx.scene.shape.Rectangle;
import minesweeper.config.MinesweeperConfig;
import minesweeper.config.MinesweeperListener;
import minesweeper.provider.GameState;
import minesweeper.provider.MinesweeperBoard;
import minesweeper.provider.MinesweeperService;
import minesweeper.provider.MinesweeperTile;

/**
 * The Minesweeper debug window. Shows the solution together with the progress of the player:
 * opened cells are tinted green, flags appear as flags and wrong flags are marked red.
 */
public class MinesweeperDebugFx extends StackPane implements MinesweeperListener {
  private final MinesweeperCellFx[][] cells;
  private final Rectangle[][] openedMarks;
  private final MinesweeperService service;
  private final CounterFx mines = new CounterFx("Mines left");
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
    this.openedMarks = new Rectangle[MinesweeperConfig.MAP_SIZE][MinesweeperConfig.MAP_SIZE];
    MinesweeperBoard map = service.getMap();

    for (int i = 0; i < MinesweeperConfig.MAP_SIZE; i++) {
      for (int j = 0; j < MinesweeperConfig.MAP_SIZE; j++) {
        cells[i][j] = new MinesweeperCellFx(map.getCell(i, j), i, j);
        Rectangle mark = new Rectangle(MinesweeperConfig.SPRITE_SIZE, MinesweeperConfig.SPRITE_SIZE);
        mark.getStyleClass().add("opened-mark");
        openedMarks[i][j] = mark;
        grid.add(cells[i][j], i, j);
        grid.add(mark, i, j);
      }
    }

    initTopbar();
    StackPane field = new StackPane(grid);
    field.getStyleClass().add("field");
    VBox screen = new VBox(12, topbar, field, createFooter());
    screen.setAlignment(Pos.TOP_CENTER);
    screen.getStyleClass().add("window");
    this.getChildren().addAll(screen);
    this.setPadding(new Insets(20));
    refresh();
  }

  private void initTopbar() {
    Label title = new Label("DEBUG");
    title.setFont(MinesweeperConfig.FONT);
    title.getStyleClass().add("hint");

    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    topbar = new HBox(title, spacer, mines);
    topbar.getStyleClass().add("header");
    topbar.setAlignment(Pos.CENTER_LEFT);
  }

  private Label createFooter() {
    Label hint = new Label("Solution - green cells are open");
    hint.setFont(MinesweeperConfig.smallFont());
    hint.getStyleClass().add("hint");
    return hint;
  }

  /**
   * Shows the current solution and the progress of the player.
   */
  private void refresh() {
    MinesweeperBoard map = service.getMap();
    MinesweeperBoard board = service.getBoard();
    for (int i = 0; i < map.getSize(); i++) {
      for (int j = 0; j < map.getSize(); j++) {
        MinesweeperTile solution = map.getCell(i, j);
        MinesweeperTile played = board.getCell(i, j);
        cells[i][j].setCell(tileFor(solution, played));
        openedMarks[i][j].setVisible(played == solution && solution != MinesweeperTile.BOMB);
      }
    }
    boolean won = service.getGameState() == GameState.WON;
    mines.valueProperty().set(won ? 0 : service.getRemainingFlags());
  }

  private static MinesweeperTile tileFor(MinesweeperTile solution, MinesweeperTile played) {
    return switch (played) {
      case FLAG -> solution == MinesweeperTile.BOMB
          ? MinesweeperTile.FLAG : MinesweeperTile.WRONGFLAG;
      case WRONGFLAG, BOMBSELECTED -> played;
      default -> solution;
    };
  }

  @Override
  public void updateMap(MinesweeperBoard map) {
    refreshOnFxThread();
  }

  @Override
  public void updateBoard(MinesweeperBoard board) {
    refreshOnFxThread();
  }

  @Override
  public void updateStatus(String status) {
    // do nothing ...
  }

  private void refreshOnFxThread() {
    if (Platform.isFxApplicationThread()) {
      refresh();
    } else {
      Platform.runLater(this::refresh);
    }
  }
}
