package com.game.deck.views;

import com.game.deck.model.GameState;
import java.text.NumberFormat;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

public final class GameOverPopup extends StackPane {
    public GameOverPopup(GameState state, Runnable onRestart, Runnable onQuit) {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(onRestart, "onRestart");
        Objects.requireNonNull(onQuit, "onQuit");

        getStyleClass().add("game-over-backdrop");

        VBox dialog = new VBox(14);
        dialog.setAlignment(Pos.CENTER);
        dialog.setPadding(new Insets(30));
        dialog.prefWidthProperty().bind(widthProperty().multiply(0.58));
        dialog.maxWidthProperty().bind(widthProperty().multiply(0.72));
        dialog.getStyleClass().add("game-over-dialog");

        Label heading = new Label("GAME OVER");
        heading.getStyleClass().add("game-over-title");

        Label subtitle = new Label("You failed to reach the required Ante Target Score.");
        subtitle.setWrapText(true);
        subtitle.setTextAlignment(TextAlignment.CENTER);
        subtitle.getStyleClass().add("game-over-subtitle");

        NumberFormat numbers = NumberFormat.getIntegerInstance();
        VBox stats = new VBox(9);
        stats.setAlignment(Pos.CENTER_LEFT);
        stats.getStyleClass().add("game-over-stats");
        stats.getChildren().addAll(
                createStat("Highest Ante Reached",
                        "Ante " + state.getHighestAnteReached()),
                createStat("Final Round Score vs Target",
                        "Score: " + numbers.format(state.getCurrentScore()) + " / "
                                + numbers.format(state.getTargetScore())),
                createStat("Highest Single Hand",
                        numbers.format(state.getHighestHandScore()) + " Chips"),
                createStat("Highest Round Score",
                        numbers.format(state.getHighestRoundScore())),
                createStat("Total Cash Accumulated",
                        "$" + numbers.format(state.getTotalCashAccumulated())));

        Button restartButton = new Button("Restart Run");
        restartButton.getStyleClass().add("btn-primary");
        restartButton.setOnAction(event -> onRestart.run());

        Button quitButton = new Button("Quit");
        quitButton.getStyleClass().add("btn-secondary");
        quitButton.setOnAction(event -> onQuit.run());

        HBox actions = new HBox(12, restartButton, quitButton);
        actions.setAlignment(Pos.CENTER);
        dialog.getChildren().addAll(heading, subtitle, stats, actions);
        getChildren().add(dialog);
    }

    private Label createStat(String title, String value) {
        Label label = new Label(title + ": " + value);
        label.setWrapText(true);
        label.getStyleClass().add("game-over-stat");
        return label;
    }
}
