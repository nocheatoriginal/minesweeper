package minesweeper.javafx;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Transform;
import javax.imageio.ImageIO;
import minesweeper.config.MinesweeperConfig;
import minesweeper.provider.GameState;
import minesweeper.provider.MinesweeperBoard;
import minesweeper.provider.MinesweeperService;
import minesweeper.provider.MinesweeperTile;

/**
 * Plays a short scripted game and writes a screenshot of the window, used for the README.
 */
public final class PreviewRendererFx {
  private static final double SCALE = 2.0;
  private static final int EXTRA_OPENS = 22;
  private static final int FLAGS = 14;

  private PreviewRendererFx() {
  }

  /**
   * Renders the preview image. Must be called on the JavaFX application thread.
   *
   * @param target The PNG file to write.
   */
  public static void render(File target) {
    MinesweeperWindowFx window = new MinesweeperWindowFx();
    Scene scene = new Scene(window);
    MinesweeperService service = window.getService();
    Random random = new Random(7);

    // Look for a board whose first cascade reveals a decent area.
    do {
      service.reset();
      openStart(service);
    } while (service.getGameState() != GameState.RUNNING || countOpen(service) < 70);

    for (int i = 0; i < EXTRA_OPENS; i++) {
      List<int[]> safe = frontier(service, false);
      if (safe.isEmpty()) {
        break;
      }
      int[] cell = safe.get(random.nextInt(safe.size()));
      service.open(cell[0], cell[1]);
    }
    List<int[]> mines = frontier(service, true);
    Collections.shuffle(mines, random);
    for (int[] cell : mines.subList(0, Math.min(FLAGS, mines.size()))) {
      service.flag(cell[0], cell[1]);
    }

    // The viewmodel updates via Platform.runLater, so wait for those to run first.
    Platform.runLater(() -> {
      window.getViewModel().freezeTimer(87);
      Platform.runLater(() -> {
        window.applyCss();
        window.resize(window.prefWidth(-1), window.prefHeight(-1));
        window.layout();
        // Keep the window's drop shadow inside the image.
        window.setClip(new Rectangle(window.getWidth(), window.getHeight()));
        SnapshotParameters params = new SnapshotParameters();
        params.setTransform(Transform.scale(SCALE, SCALE));
        params.setFill(Color.TRANSPARENT);
        WritableImage image = scene.getRoot().snapshot(params, null);
        try {
          write(image, target);
          System.out.println("Preview written to " + target.getAbsolutePath());
        } catch (IOException e) {
          System.err.println("Could not write preview: " + e.getMessage());
        }
        Platform.exit();
      });
    });
  }

  private static void openStart(MinesweeperService service) {
    MinesweeperBoard board = service.getBoard();
    for (int r = 0; r < board.getSize(); r++) {
      for (int c = 0; c < board.getSize(); c++) {
        if (board.getCell(r, c) == MinesweeperTile.START) {
          service.open(r, c);
          return;
        }
      }
    }
  }

  private static int countOpen(MinesweeperService service) {
    int count = 0;
    MinesweeperBoard board = service.getBoard();
    for (int r = 0; r < board.getSize(); r++) {
      for (int c = 0; c < board.getSize(); c++) {
        if (board.getCell(r, c) != MinesweeperTile.CLOSED) {
          count++;
        }
      }
    }
    return count;
  }

  /**
   * Closed cells that touch an opened number, either mines or safe cells.
   */
  private static List<int[]> frontier(MinesweeperService service, boolean wantMines) {
    MinesweeperBoard board = service.getBoard();
    MinesweeperBoard map = service.getMap();
    int size = MinesweeperConfig.MAP_SIZE;
    List<int[]> result = new ArrayList<>();
    for (int r = 0; r < size; r++) {
      for (int c = 0; c < size; c++) {
        if (board.getCell(r, c) != MinesweeperTile.CLOSED) {
          continue;
        }
        boolean isMine = map.getCell(r, c) == MinesweeperTile.BOMB;
        if (isMine == wantMines && touchesOpen(board, r, c)) {
          result.add(new int[] {r, c});
        }
      }
    }
    return result;
  }

  private static boolean touchesOpen(MinesweeperBoard board, int row, int col) {
    for (int dr = -1; dr <= 1; dr++) {
      for (int dc = -1; dc <= 1; dc++) {
        int r = row + dr;
        int c = col + dc;
        if (r >= 0 && c >= 0 && r < board.getSize() && c < board.getSize()) {
          MinesweeperTile t = board.getCell(r, c);
          if (t != MinesweeperTile.CLOSED && t != MinesweeperTile.FLAG) {
            return true;
          }
        }
      }
    }
    return false;
  }

  private static void write(WritableImage image, File target) throws IOException {
    int w = (int) image.getWidth();
    int h = (int) image.getHeight();
    BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    PixelReader reader = image.getPixelReader();
    for (int y = 0; y < h; y++) {
      for (int x = 0; x < w; x++) {
        out.setRGB(x, y, reader.getArgb(x, y));
      }
    }
    ImageIO.write(out, "png", target);
  }
}
