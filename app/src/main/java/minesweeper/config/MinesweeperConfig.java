package minesweeper.config;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Configuration class for Minesweeper.
 */
public class MinesweeperConfig {
  private static final double multiplier = 1.0;
  public static final int SPRITE_SIZE = (int) (36 / multiplier);
  public static final int MAP_SIZE = (int) (16 * multiplier);
  public static final int BOMB_COUNT = (int) (40 * multiplier);
  public static final boolean NO_GUESSING_MODE = true;
  public static final Color BACKGROUND_COLOR = Color.web("#c0c0c0");
  public static final Color STATUS_COLOR = Color.web("#808080");
  public static final String FONT_PATH = "/fonts/mine-sweeper.ttf";
  public static final String STYLESHEET = "/styles/minesweeper.css";
  public static final Font FONT = loadFont(20);
  public static OperatingMode MODE = OperatingMode.PRODUCTION;

  private static Font digitFont;
  private static Font smallFont;

  /**
   * Font used by the counters in the header.
   *
   * @return The digit font.
   */
  public static Font digitFont() {
    if (digitFont == null) {
      digitFont = loadFont(26);
    }
    return digitFont;
  }

  /**
   * Font used by captions and the hint line.
   *
   * @return The small font.
   */
  public static Font smallFont() {
    if (smallFont == null) {
      smallFont = loadFont(11);
    }
    return smallFont;
  }

  private static Font loadFont(double size) {
    Font font = Font.loadFont(MinesweeperConfig.class.getResourceAsStream(FONT_PATH), size);
    return font != null ? font : Font.font("Monospaced", size);
  }
}
