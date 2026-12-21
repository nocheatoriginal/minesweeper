package minesweeper.javafx;

import java.util.function.Consumer;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import minesweeper.config.MinesweeperConfig;
import minesweeper.javafx.viewmodel.MinesweeperViewmodel;
import minesweeper.provider.MinesweeperTile;

/**
 * Handles mouse and keyboard input for the play field.
 */
class BoardInputFx {
  /** How far the pointer may slip off a cell before a left click is cancelled. */
  private static final double SLIP_TOLERANCE = 8;
  /** Ignore clicks right after the game ended, so a double click can't skip the result. */
  private static final long GAME_END_GUARD_MS = 700;

  private final MinesweeperCellFx[][] cells;
  private final MinesweeperViewmodel viewModel;
  private final Consumer<Boolean> onArmed;
  private final ClickInterpreter clicks = new ClickInterpreter();
  private final BooleanProperty flagMode = new SimpleBooleanProperty(false);
  private MinesweeperCellFx pressed;
  private MinesweeperCellFx hovered;
  private long gameEndedAt = Long.MIN_VALUE / 2;

  BoardInputFx(GridPane grid, MinesweeperCellFx[][] cells, MinesweeperViewmodel viewModel,
               Consumer<Boolean> onArmed) {
    this.cells = cells;
    this.viewModel = viewModel;
    this.onArmed = onArmed;

    grid.setOnMousePressed(this::onPressed);
    grid.setOnMouseDragged(this::onDragged);
    grid.setOnMouseReleased(this::onReleased);
    grid.setOnMouseMoved(event -> hovered = cellAt(event));
    grid.setOnMouseExited(event -> hovered = null);

    viewModel.gameStateProperty().addListener((observable, oldState, newState) -> {
      clicks.cancel();
      showPressed(null);
    });
  }

  BooleanProperty flagModeProperty() {
    return flagMode;
  }

  void onKeyPressed(KeyEvent event) {
    if (event.isShortcutDown() || event.isAltDown() || event.isControlDown()) {
      return;
    }
    switch (event.getCode()) {
      case F, SPACE -> {
        if (hovered != null) {
          viewModel.flag(hovered.getX(), hovered.getY());
        }
      }
      case M -> flagMode.set(!flagMode.get());
      case N, F2 -> viewModel.restart();
      default -> {
        return;
      }
    }
    event.consume();
  }

  private void onPressed(MouseEvent event) {
    MinesweeperCellFx cell = cellAt(event);
    if (cell == null || now() - gameEndedAt < GAME_END_GUARD_MS) {
      clicks.cancel();
      showPressed(null);
      return;
    }
    boolean primary = event.getButton() == MouseButton.PRIMARY;
    boolean otherDown = event.isSecondaryButtonDown() || event.isMiddleButtonDown();
    ClickInterpreter.Action action = clicks.press(
        cell.getX() * MinesweeperConfig.MAP_SIZE + cell.getY(), primary,
        event.getButton() == MouseButton.SECONDARY, event.isControlDown(), otherDown, now());
    showPressed(clicks.isArmed() ? cell : null);
    if (action == ClickInterpreter.Action.FLAG) {
      viewModel.flag(cell.getX(), cell.getY());
    }
  }

  private void onDragged(MouseEvent event) {
    hovered = cellAt(event);
    if (clicks.isArmed() && !isNear(pressed, event)) {
      clicks.cancel();
      showPressed(null);
    }
  }

  private void onReleased(MouseEvent event) {
    MinesweeperCellFx cell = pressed;
    ClickInterpreter.Action action = clicks.release(event.getButton() == MouseButton.PRIMARY);
    if (!clicks.isArmed()) {
      showPressed(null);
    }
    if (action != ClickInterpreter.Action.OPEN || cell == null) {
      return;
    }
    boolean wasOver = viewModel.isGameOver();
    boolean flaggable = cell.getCell() == MinesweeperTile.CLOSED
        || cell.getCell() == MinesweeperTile.FLAG;
    if (flagMode.get() && flaggable && !wasOver) {
      viewModel.flag(cell.getX(), cell.getY());
    } else {
      viewModel.open(cell.getX(), cell.getY());
    }
    if (!wasOver && viewModel.isGameOver()) {
      gameEndedAt = now();
    }
  }

  private void showPressed(MinesweeperCellFx cell) {
    if (pressed != null) {
      pressed.setPressedLook(false);
    }
    pressed = cell;
    if (cell != null) {
      cell.setPressedLook(!flagMode.get());
    }
    onArmed.accept(cell != null && cell.isOpenable() && !flagMode.get());
  }

  private MinesweeperCellFx cellAt(MouseEvent event) {
    int x = (int) Math.floor(event.getX() / MinesweeperConfig.SPRITE_SIZE);
    int y = (int) Math.floor(event.getY() / MinesweeperConfig.SPRITE_SIZE);
    boolean inside = x >= 0 && y >= 0 && x < cells.length && y < cells.length;
    return inside ? cells[x][y] : null;
  }

  private static boolean isNear(MinesweeperCellFx cell, MouseEvent event) {
    double size = MinesweeperConfig.SPRITE_SIZE;
    double dx = event.getX() - cell.getX() * size;
    double dy = event.getY() - cell.getY() * size;
    return dx >= -SLIP_TOLERANCE && dy >= -SLIP_TOLERANCE
        && dx <= size + SLIP_TOLERANCE && dy <= size + SLIP_TOLERANCE;
  }

  private static long now() {
    return System.nanoTime() / 1_000_000;
  }
}
