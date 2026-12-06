package com.game.deck.views;

import com.game.deck.model.GameState;
import com.game.deck.occurrences.Occurrence;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class OccurrenceSelectionView extends StackPane {
    private final GameState gameState;
    private final Runnable onComplete;
    private final VBox content = new VBox(16);

    public OccurrenceSelectionView(GameState gameState, Runnable onComplete) {
        this.gameState = gameState;
        this.onComplete = onComplete;
        // Backdrop and content
        getStyleClass().add("occurrence-modal-backdrop");
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(24));
        content.prefWidthProperty().bind(widthProperty().multiply(0.84));
        content.maxWidthProperty().bind(widthProperty().multiply(0.84));
        content.prefHeightProperty().bind(heightProperty().multiply(0.84));
        content.maxHeightProperty().bind(heightProperty().multiply(0.84));
        content.getStyleClass().add("occurrence-modal");
        getChildren().add(content);
        showOffers();
    }

    private void showOffers() {
        // Heading
        Label title = new Label("PRE-ROUND OCCURRENCE");
        title.getStyleClass().add("occurrence-title");
        Label subtitle = new Label("Choose one event before starting the round.");
        subtitle.getStyleClass().add("occurrence-subtitle");
        // Cards
        HBox cards = new HBox(30);
        cards.setAlignment(Pos.CENTER);
        cards.setMaxWidth(Double.MAX_VALUE);
        for (Occurrence occurrence : Occurrence.createRandomOffers(2)) {
            // Card
            VBox card = new VBox(10);
            card.setAlignment(Pos.CENTER);
            card.setMinWidth(320);
            card.setMaxWidth(380);
            card.setMinHeight(420);
            card.prefWidthProperty().bind(content.widthProperty()
                    .subtract(content.getPadding().getLeft() + content.getPadding().getRight())
                    .subtract(cards.getSpacing())
                    .divide(2));
            card.getStyleClass().add("occurrence-card");
            // Labels
            Label name = new Label(occurrence.getTitle());
            name.getStyleClass().add("occurrence-card-title");
            Label description = new Label(occurrence.getDescription());
            description.setWrapText(true);
            description.getStyleClass().add("occurrence-description");
            // Button
            Button choose = new Button("Choose");
            choose.getStyleClass().add("btn-primary");
            choose.getStyleClass().add("occurrence-select-button");
            choose.setOnAction(event -> select(occurrence));
            card.getChildren().addAll(name, description, choose);
            cards.getChildren().add(card);
        }
        content.getChildren().setAll(title, subtitle, cards);
    }

    private void select(Occurrence occurrence) {
        if (!occurrence.isInteractive()) {
            occurrence.execute(gameState);
            onComplete.run();
            return;
        }
        // Event
        Node eventView = occurrence.createView(gameState, onComplete);
        if (eventView == null) throw new IllegalStateException("Interactive occurrence did not provide a view");
        if (eventView instanceof Region region) {
            region.setMaxWidth(Math.min(800, getWidth() * 0.82));
            region.setMaxHeight(getHeight() * 0.82);
        }
        content.getChildren().setAll(eventView);
    }
}
