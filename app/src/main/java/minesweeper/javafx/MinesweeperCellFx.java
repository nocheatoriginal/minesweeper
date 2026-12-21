package minesweeper.javafx;

import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import minesweeper.config.MinesweeperConfig;
import minesweeper.provider.MinesweeperTile;

/**
 * Minesweeper cell class for JavaFX.
 */
public class MinesweeperCellFx extends StackPane {
  private final ImageView imageView;
  private final Rectangle highlight;
  private final int xpos;
  private final int ypos;
  private MinesweeperTile tile;

  /**
   * Creates a new Minesweeper cell.
   *
   * @param tile The tile.
   * @param xpos The x position.
   * @param ypos The y position.
   */
  public MinesweeperCellFx(MinesweeperTile tile, int xpos, int ypos) {
    super();
    this.xpos = xpos;
    this.ypos = ypos;
    imageView = new ImageView();
    highlight = new Rectangle(MinesweeperConfig.SPRITE_SIZE, MinesweeperConfig.SPRITE_SIZE);
    highlight.getStyleClass().add("cell-highlight");
    highlight.setMouseTransparent(true);
    highlight.visibleProperty().bind(hoverProperty());
    getChildren().addAll(imageView, highlight);
    getStyleClass().add("cell");
    setCell(tile);
  }

  public MinesweeperTile getCell() {
    return tile;
  }

  /**
   * Shows the given tile.
   *
   * @param tile The tile to show.
   */
  public void setCell(MinesweeperTile tile) {
    this.tile = tile;
    imageView.setImage(tile.getSprite());
    highlight.setOpacity(isOpenable() ? 1 : 0);
  }

  /**
   * Shows a covered cell as pushed in while the mouse is held down on it.
   *
   * @param pressed Whether the cell is being pressed.
   */
  void setPressedLook(boolean pressed) {
    boolean pushIn = pressed && tile == MinesweeperTile.CLOSED;
    imageView.setImage((pushIn ? MinesweeperTile.OPEN : tile).getSprite());
  }

  /**
   * Whether the cell is still covered and can be opened.
   *
   * @return true for closed and start cells.
   */
  public boolean isOpenable() {
    return tile == MinesweeperTile.CLOSED || tile == MinesweeperTile.START;
  }

  public int getX() {
    return xpos;
  }

  public int getY() {
    return ypos;
  }
}
