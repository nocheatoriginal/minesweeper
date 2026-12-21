package minesweeper.javafx;

import javafx.scene.Group;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import minesweeper.provider.GameState;

/**
 * A small vector face that reflects the state of the game.
 */
public class StatusFaceFx extends Group {
  private static final double R = 13;

  private final Group eyes = new Group();
  private final Group shades = new Group();
  private final Group crosses = new Group();
  private final Arc smile = new Arc(0, 2, 6.5, 5, 200, 140);
  private final Arc frown = new Arc(0, 9, 6, 4, 20, 140);
  private final Circle gasp = new Circle(0, 5, 3);
  private GameState state = GameState.READY;
  private boolean tense;

  /**
   * Creates the face.
   */
  public StatusFaceFx() {
    Circle head = new Circle(0, 0, R);
    head.getStyleClass().add("face-head");

    eyes.getChildren().addAll(dot(-4.5, -3.5), dot(4.5, -3.5));

    Rectangle leftLens = lens(-8.5);
    Rectangle rightLens = lens(1.5);
    Line bridge = new Line(-1.5, -3.5, 1.5, -3.5);
    bridge.getStyleClass().add("face-line");
    shades.getChildren().addAll(leftLens, rightLens, bridge);

    crosses.getChildren().addAll(cross(-4.5, -3.5), cross(4.5, -3.5));

    for (Arc arc : new Arc[] {smile, frown}) {
      arc.setType(ArcType.OPEN);
      arc.getStyleClass().add("face-line");
    }
    gasp.getStyleClass().add("face-line");

    getChildren().addAll(head, eyes, shades, crosses, smile, frown, gasp);
    update();
  }

  public void setState(GameState state) {
    this.state = state;
    update();
  }

  /**
   * Shows a nervous expression while a cell is being pressed.
   *
   * @param tense Whether the mouse is held down over a cell.
   */
  public void setTense(boolean tense) {
    this.tense = tense && (state == GameState.READY || state == GameState.RUNNING);
    update();
  }

  private void update() {
    boolean won = state == GameState.WON;
    boolean lost = state == GameState.LOST;
    shades.setVisible(won);
    crosses.setVisible(lost);
    eyes.setVisible(!won && !lost);
    frown.setVisible(lost);
    gasp.setVisible(tense && !lost);
    smile.setVisible(!lost && !tense);
  }

  private static Circle dot(double x, double y) {
    Circle c = new Circle(x, y, 1.8);
    c.getStyleClass().add("face-feature");
    return c;
  }

  private static Rectangle lens(double x) {
    Rectangle r = new Rectangle(x, -6, 7, 5);
    r.setArcWidth(3);
    r.setArcHeight(3);
    r.getStyleClass().add("face-feature");
    return r;
  }

  private static Group cross(double x, double y) {
    Shape a = new Line(x - 2.2, y - 2.2, x + 2.2, y + 2.2);
    Shape b = new Line(x - 2.2, y + 2.2, x + 2.2, y - 2.2);
    a.getStyleClass().add("face-line");
    b.getStyleClass().add("face-line");
    return new Group(a, b);
  }
}
