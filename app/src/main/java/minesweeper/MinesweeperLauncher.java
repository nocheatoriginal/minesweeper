package minesweeper;

import java.io.File;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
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

    Scene scene = new Scene(window);
    primaryStage.setTitle("Minesweeper");
    primaryStage.setScene(scene);
    primaryStage.setResizable(false);
    primaryStage.getIcons().add(new Image(
        MinesweeperLauncher.class.getResourceAsStream("/sprites/icon.png")));
    primaryStage.show();

    debugMode(window.getService());
  }

  private void debugMode(MinesweeperService service) {
    if (MinesweeperConfig.MODE != OperatingMode.DEBUG) {
      return;
    }

    MinesweeperDebugFx debugWindow = new MinesweeperDebugFx(service);
    Scene debugScene = new Scene(debugWindow);
    debugScene.getStylesheets().add(MinesweeperWindowFx.stylesheet());
    Stage debugStage = new Stage();
    debugStage.setTitle("DEBUG");
    debugStage.setScene(debugScene);
    debugStage.setResizable(false);
    debugStage.show();

    Logger logger = Logger.getLogger(MinesweeperLauncher.class.getName());
    logger.warning("The application runs in debug mode!");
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
