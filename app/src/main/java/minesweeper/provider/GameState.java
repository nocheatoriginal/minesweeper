package minesweeper.provider;

/**
 * The phases a Minesweeper game goes through.
 */
public enum GameState {
  /** Waiting for the first cell to be opened. */
  READY,
  /** At least one cell has been opened and the game is still going. */
  RUNNING,
  /** All safe cells have been opened. */
  WON,
  /** A mine has been opened. */
  LOST
}
