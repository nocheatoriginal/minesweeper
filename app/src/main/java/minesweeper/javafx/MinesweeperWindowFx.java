package minesweeper.javafx;

import javafx.geometry.Insets;
import javafx.scene.layout.StackPane;
import minesweeper.config.MinesweeperConfig;
import minesweeper.javafx.viewmodel.MinesweeperViewmodel;
import minesweeper.provider.MinesweeperService;

/**
 * Minesweeper window class for JavaFX.
 */
public class MinesweeperWindowFx extends StackPane {
  private final MinesweeperService service;
  private final MinesweeperViewmodel viewModel;

  /**
   * Creates a new Minesweeper window.
   */
  public MinesweeperWindowFx() {
    super();
    service = new MinesweeperService();
    viewModel = new MinesweeperViewmodel(service);
    MinesweeperBoardFx board = new MinesweeperBoardFx(viewModel);
    this.getChildren().add(board);
    setPadding(new Insets(20));
    getStylesheets().add(stylesheet());
  }

  /**
   * Returns the URL of the application stylesheet.
   *
   * @return The stylesheet URL.
   */
  public static String stylesheet() {
    return MinesweeperWindowFx.class.getResource(MinesweeperConfig.STYLESHEET).toExternalForm();
  }

  public MinesweeperService getService() {
    return service;
  }

  public MinesweeperViewmodel getViewModel() {
    return viewModel;
  }
}
