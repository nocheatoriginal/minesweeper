package minesweeper;

import java.io.File;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import minesweeper.config.MinesweeperConfig;
import minesweeper.config.OperatingMode;
import minesweeper.javafx.MinesweeperDebugFx;
import minesweeper.javafx.MinesweeperWindowFx;
import minesweeper.javafx.PreviewRendererFx;
import minesweeper.provider.MinesweeperService;

import java.util.logging.Logger;

/**
 * Minesweeper launcher class for JavaFX.
 */
public class MinesweeperLauncher extends Application {
  private static File previewTarget;

  @Override
  public void start(Stage primaryStage) {
    if (previewTarget != null) {
      PreviewRendererFx.render(previewTarget);
      return;
    }

    MinesweeperWindowFx window = new MinesweeperWindowFx();

    VBox root = new VBox(window);
    Scene scene = new Scene(root);
    scene.getStylesheets().add(MinesweeperWindowFx.stylesheet());
    primaryStage.setTitle("Minesweeper");
    primaryStage.setScene(scene);
    primaryStage.setResizable(false);
    primaryStage.getIcons().add(new Image(
        MinesweeperLauncher.class.getResourceAsStream("/sprites/icon.png")));
    primaryStage.show();

    debugMode(primaryStage, root, window.getService());
  }

  private void debugMode(Stage primaryStage, VBox root, MinesweeperService service) {
    if (MinesweeperConfig.MODE != OperatingMode.DEBUG) {
      return;
    }

    Stage debugStage = new Stage();
    VBox debugRoot = new VBox(createDebugMenu(debugStage), new MinesweeperDebugFx(service));
    Scene debugScene = new Scene(debugRoot);
    debugScene.getStylesheets().add(MinesweeperWindowFx.stylesheet());
    debugStage.setTitle("DEBUG");
    debugStage.setScene(debugScene);
    debugStage.setResizable(false);

    // The menu bar belongs to the focused window, so both windows need one.
    root.getChildren().add(0, createDebugMenu(debugStage));
    primaryStage.sizeToScene();
    // Don't keep running with only the debug window left.
    primaryStage.setOnHidden(event -> Platform.exit());
    debugStage.show();

    Logger logger = Logger.getLogger(MinesweeperLauncher.class.getName());
    logger.warning("The application runs in debug mode!");
  }

  /**
   * Creates a menu to show or hide the debug window. On macOS it appears in the system menu bar.
   */
  private static MenuBar createDebugMenu(Stage debugStage) {
    CheckMenuItem toggle = new CheckMenuItem("Show Debug Window");
    toggle.setAccelerator(KeyCombination.keyCombination("Shortcut+D"));
    toggle.setOnAction(event -> {
      if (debugStage.isShowing()) {
        debugStage.hide();
      } else {
        debugStage.show();
        debugStage.toFront();
      }
    });
    debugStage.showingProperty().addListener((observable, wasShowing, showing) ->
        toggle.setSelected(showing));

    MenuBar menuBar = new MenuBar(new Menu("Debug", null, toggle));
    menuBar.setUseSystemMenuBar(true);
    return menuBar;
  }

  public static void main(String[] args) {
    if (args.length > 0 && args[0].equals("DEBUG")) {
      MinesweeperConfig.MODE = OperatingMode.DEBUG;
    }
    if (args.length > 0 && args[0].equals("PREVIEW")) {
      previewTarget = new File(args.length > 1 ? args[1] : "preview.png");
    }

    launch(args);
  }
}
