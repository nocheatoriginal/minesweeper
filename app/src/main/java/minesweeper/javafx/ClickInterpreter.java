package minesweeper.javafx;

/**
 * Turns raw mouse presses and releases into game actions.
 *
 * <p>Flags are set on press, cells are opened on release. A right click can therefore never open a
 * cell, and an unintended left press can be cancelled by moving away from the cell.
 */
public class ClickInterpreter {
  /** Ignore left clicks on a cell this soon after its flag changed (stray trackpad taps). */
  static final long FLAG_GUARD_MS = 300;

  /** What a mouse event means for the game. */
  public enum Action { NONE, OPEN, FLAG }

  private static final int NO_CELL = -1;

  private int armedCell = NO_CELL;
  private int lastFlagCell = NO_CELL;
  private long lastFlagTime;

  /**
   * Handles a pressed mouse button.
   *
   * @param cell      The index of the cell below the pointer.
   * @param primary   Whether the left button was pressed.
   * @param secondary Whether the right button was pressed.
   * @param control   Whether the control key is held, which is a right click on macOS.
   * @param otherDown Whether another button was already held down.
   * @param now       The current time in milliseconds.
   * @return The action to perform right away.
   */
  public Action press(int cell, boolean primary, boolean secondary, boolean control,
                      boolean otherDown, long now) {
    // Any further button cancels a pending left click.
    armedCell = NO_CELL;
    if (secondary || (primary && control)) {
      lastFlagCell = cell;
      lastFlagTime = now;
      return Action.FLAG;
    }
    boolean stray = cell == lastFlagCell && now - lastFlagTime < FLAG_GUARD_MS;
    if (primary && !otherDown && !stray) {
      armedCell = cell;
    }
    return Action.NONE;
  }

  /**
   * Handles a released mouse button.
   *
   * @param primary Whether the left button was released.
   * @return {@link Action#OPEN} if a valid left click was completed.
   */
  public Action release(boolean primary) {
    if (!primary || armedCell == NO_CELL) {
      return Action.NONE;
    }
    armedCell = NO_CELL;
    return Action.OPEN;
  }

  /** Cancels a pending left click. */
  public void cancel() {
    armedCell = NO_CELL;
  }

  public boolean isArmed() {
    return armedCell != NO_CELL;
  }
}
