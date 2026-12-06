package com.game.deck.views;

import java.util.Objects;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

public final class RoundSummaryView extends StackPane {
    public RoundSummaryView(String title, String message, Runnable onDismiss, String... details) {
        Objects.requireNonNull(onDismiss, "onDismiss");
        // Backdrop
        getStyleClass().add("round-summary-backdrop");

        // Dialog
        StackPane dialog = new StackPane();
        dialog.prefWidthProperty().bind(widthProperty().multiply(0.504));
        dialog.maxWidthProperty().bind(widthProperty().multiply(0.504));
        dialog.prefHeightProperty().bind(heightProperty().multiply(0.432));
        dialog.maxHeightProperty().bind(heightProperty().multiply(0.432));
        dialog.getStyleClass().add("round-summary-dialog");

        // Labels
        VBox content = new VBox(12);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(24));
        content.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        Label heading = new Label(title);
        heading.getStyleClass().add("round-summary-title");
        Label summary = new Label(message);
        summary.setWrapText(true);
        summary.setMaxWidth(Double.MAX_VALUE);
        summary.setAlignment(Pos.CENTER);
        summary.setTextAlignment(TextAlignment.CENTER);
        summary.getStyleClass().add("round-summary-message");
        content.getChildren().addAll(heading, summary);

        // Details
        for (String detail : details) {
            Label detailLabel = new Label(detail);
            detailLabel.setWrapText(true);
            detailLabel.setMaxWidth(Double.MAX_VALUE);
            detailLabel.setAlignment(Pos.CENTER);
            detailLabel.setTextAlignment(TextAlignment.CENTER);
            detailLabel.getStyleClass().add("round-summary-detail");
            content.getChildren().add(detailLabel);
        }

        // Button
        Button closeButton = new Button("X");
        closeButton.getStyleClass().add("round-summary-close");
        closeButton.setOnAction(event -> onDismiss.run());
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        StackPane.setMargin(closeButton, new Insets(8));

        dialog.getChildren().addAll(content, closeButton);
        getChildren().add(dialog);
    }
}