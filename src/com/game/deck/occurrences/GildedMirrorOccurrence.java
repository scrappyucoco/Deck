package com.game.deck.occurrences;

import com.game.deck.exception.InvalidGameActionException;
import com.game.deck.model.GameState;
import com.game.deck.model.GameState.StatusDuration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class GildedMirrorOccurrence extends Occurrence {
    private static final String REACH_RESULT =
            "The mirror shatters upon contact! Shards of glass clutter your hand, reducing your Hand Size by 1 for this round and spilling $4 cash.";
    private static final String POLISH_RESULT =
            "A lingering blinding glare spreads across the glass, permanently dampening your hand chip calculations for this run.";

    public GildedMirrorOccurrence() {
        super("Gilded Mirror",
                "An ornate, glowing mirror hovers in a dark velvet frame. Your reflection smiles warmly and points to a sparkling pile of multipliers inside the glass, inviting you to reach through.");
    }

    @Override
    public void execute(GameState state) {
        System.out.println("[OCCURRENCE] A glowing mirror promises fortune from beyond its glass.");
    }

    @Override
    public void onPass(GameState state) {
    }

    @Override
    public void onFail(GameState state) {
    }

    @Override
    public boolean isInteractive() {
        return true;
    }

    @Override
    public Node createView(GameState state, Runnable onComplete) {
        VBox root = new VBox(14);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(32));
        root.setPrefWidth(760);
        root.setMinWidth(450);
        root.setMaxWidth(800);
        root.setMinHeight(450);
        root.getStyleClass().add("occurrence-trial");

        Label header = new Label("THE GILDED MIRROR");
        header.getStyleClass().add("occurrence-title");

        Label story = new Label(
                "An ornate mirror glows within its dark velvet frame. Your reflection smiles "
                        + "warmly, then points through the glass to a sparkling fortune of "
                        + "multipliers, waiting just beyond your reach.");
        story.getStyleClass().add("occurrence-prompt");
        story.setWrapText(true);
        story.setMaxWidth(700);

        Label invitation = new Label(
                "\"Go on,\" your reflection whispers. \"A little reach, a little polish, and fortune is yours.\"");
        invitation.getStyleClass().add("occurrence-description");
        invitation.setWrapText(true);
        invitation.setMaxWidth(700);

        Button reachButton = createChoiceButton(
                "Reach into the Glass.");

        Button polishButton = createChoiceButton(
                "Politely Polish the Mirror");

        Label dialogue = new Label();
        dialogue.getStyleClass().add("occurrence-result");
        dialogue.setWrapText(true);
        dialogue.setMaxWidth(700);
        dialogue.setVisible(false);
        dialogue.setManaged(false);

        Button continueButton = new Button("Continue to Round");
        continueButton.getStyleClass().add("btn-primary");
        configureOccurrenceButton(continueButton);
        continueButton.setVisible(false);
        continueButton.setManaged(false);

        reachButton.setOnAction(event -> {
            try {
                state.changeRoundHandSize(-1);
                state.loseCash(4);
                state.addOccurrenceStatus("-1 Hand Size (this round)", StatusDuration.ROUND);
                dialogue.setText(REACH_RESULT);
                finishChoice(reachButton, polishButton, dialogue, continueButton);
            } catch (InvalidGameActionException exception) {
                dialogue.setText(exception.getMessage());
                dialogue.setVisible(true);
                dialogue.setManaged(true);
            }
        });

        polishButton.setOnAction(event -> {
            state.deductBaseChips(10);
            state.addOccurrenceStatus("-10 Base Chips (this run)", StatusDuration.RUN);
            dialogue.setText(POLISH_RESULT);
            finishChoice(reachButton, polishButton, dialogue, continueButton);
        });

        continueButton.setOnAction(event -> {
            if (onComplete != null) {
                onComplete.run();
            } else if (root.getParent() instanceof Pane parent) {
                parent.getChildren().remove(root);
            }
        });

        root.getChildren().addAll(header, story, invitation, reachButton, polishButton,
                dialogue, continueButton);
        return root;
    }

    private Button createChoiceButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("occurrence-fragment");
        button.setWrapText(true);
        button.setPrefWidth(500);
        button.setMaxWidth(500);
        configureOccurrenceButton(button);
        return button;
    }

    private void finishChoice(Button reachButton, Button polishButton,
            Label dialogue, Button continueButton) {
        reachButton.setDisable(true);
        polishButton.setDisable(true);
        dialogue.setVisible(true);
        dialogue.setManaged(true);
        continueButton.setVisible(true);
        continueButton.setManaged(true);
    }
}
