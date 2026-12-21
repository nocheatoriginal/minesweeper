package minesweeper.javafx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import minesweeper.javafx.ClickInterpreter.Action;
import org.junit.jupiter.api.Test;

class TestClickInterpreter {
  private final ClickInterpreter clicks = new ClickInterpreter();

  private Action left(int cell, long now) {
    return clicks.press(cell, true, false, false, false, now);
  }

  private Action right(int cell, boolean leftDown, long now) {
    return clicks.press(cell, false, true, false, leftDown, now);
  }

  @Test
  void leftClickOpensOnRelease() {
    assertEquals(Action.NONE, left(1, 1000));
    assertEquals(Action.OPEN, clicks.release(true));
  }

  @Test
  void rightClickFlagsOnceAndNeverOpens() {
    assertEquals(Action.FLAG, right(1, false, 1000));
    assertEquals(Action.NONE, clicks.release(false));
  }

  @Test
  void controlClickFlagsAndNeverOpens() {
    assertEquals(Action.FLAG, clicks.press(1, true, false, true, false, 1000));
    assertEquals(Action.NONE, clicks.release(true));
  }

  @Test
  void rightPressCancelsPendingLeftClick() {
    left(1, 1000);
    assertEquals(Action.FLAG, right(1, true, 1010));
    assertEquals(Action.NONE, clicks.release(true));
    assertEquals(Action.NONE, clicks.release(false));
  }

  @Test
  void leftPressWhileRightIsHeldIsIgnored() {
    right(1, false, 1000);
    clicks.press(2, true, false, false, true, 2000);
    assertEquals(Action.NONE, clicks.release(true));
  }

  @Test
  void strayLeftClickRightAfterFlagIsIgnored() {
    right(1, false, 1000);
    clicks.release(false);
    left(1, 1100);
    assertEquals(Action.NONE, clicks.release(true));
    left(1, 1000 + ClickInterpreter.FLAG_GUARD_MS);
    assertEquals(Action.OPEN, clicks.release(true));
  }

  @Test
  void otherButtonsDoNothing() {
    assertEquals(Action.NONE, clicks.press(1, false, false, false, false, 1000));
    assertFalse(clicks.isArmed());
    assertEquals(Action.NONE, clicks.release(false));
  }

  @Test
  void cancelledClickDoesNotOpen() {
    left(1, 1000);
    clicks.cancel();
    assertEquals(Action.NONE, clicks.release(true));
  }
}
