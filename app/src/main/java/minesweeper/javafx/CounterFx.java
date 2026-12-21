package minesweeper.javafx;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import minesweeper.config.MinesweeperConfig;

/**
 * A three digit counter in the style of an LED display, with a caption below.
 */
public class CounterFx extends VBox {
  private final IntegerProperty value = new SimpleIntegerProperty();

  /**
   * Creates a new counter.
   *
   * @param caption The caption shown below the digits.
   */
  public CounterFx(String caption) {
    Label digits = new Label();
    digits.getStyleClass().add("digits");
    digits.setFont(MinesweeperConfig.digitFont());
    digits.textProperty().bind(value.map(v -> String.format("%03d", Math.max(-99, v.intValue()))));

    StackPane display = new StackPane(digits);
    display.getStyleClass().add("display");

    Label label = new Label(caption.toUpperCase());
    label.getStyleClass().add("caption");
    label.setFont(MinesweeperConfig.smallFont());

    getChildren().addAll(display, label);
    getStyleClass().add("counter");
    setAlignment(Pos.CENTER);
    setSpacing(4);
  }

  public IntegerProperty valueProperty() {
    return value;
  }
}
