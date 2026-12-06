package com.game.deck.occurrences;

import com.game.deck.model.GameState;
import com.game.deck.model.GameState.StatusDuration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.util.concurrent.ThreadLocalRandom;

public class QuantumBoxOccurrence extends Occurrence {
    private static final String OPEN_DIALOGUE =
            "The flickering stops! Energy surges through your deck, granting +1 extra Hand for this round and $10 cash!";
    private static final String ABSORB_DIALOGUE =
            "You absorb the theoretical superposition energy directly into your scoring engine (+2 Base Mult)!";

    public QuantumBoxOccurrence() {
        super("Quantum Box",
                "A glowing glass cube flickers between an Ace of Spades and a 2 of Clubs.");
    }

    @Override
    public void execute(GameState state) {
        System.out.println("[OCCURRENCE] A glowing quantum box hovers before you.");
    }

    @Override
    public void onPass(GameState state) {
        openBox(state);
    }

    @Override
    public void onFail(GameState state) {
        absorbSuperposition(state);
    }

    @Override
    public boolean isInteractive() {
        return true;
    }

    @Override
    public Node createView(GameState state, Runnable onComplete) {
        // Panel
        VBox root = new VBox(14);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(32));
        root.setPrefWidth(760);
        root.setMinWidth(450);
        root.setMaxWidth(800);
        root.setMinHeight(450);
        root.getStyleClass().add("occurrence-trial");

        // Label
        Label header = new Label("INFINITE POTENTIAL");
        header.getStyleClass().add("occurrence-title");
        header.setStyle("-fx-text-fill: #ffd700; -fx-font-size: 24px; -fx-font-weight: bold;");

        Label story = new Label(
                "A glowing glass cube hovers in front of you. Inside, a card rapidly flickers "
                        + "between an Ace of Spades and a 2 of Clubs.");
        story.getStyleClass().add("occurrence-prompt");
        story.setWrapText(true);
        story.setMaxWidth(700);

        Label plaque = new Label("\"Until observed, this box holds infinite potential.\"");
        plaque.getStyleClass().add("occurrence-description");
        plaque.setWrapText(true);
        plaque.setMaxWidth(700);

        // Buttons
        Button openButton = createChoiceButton("Open the Box (Collapse Wave Function)");
        Button leaveButton = createChoiceButton("Leave Unobserved (Absorb Superposition)");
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

        // Result
        Runnable finishChoice = () -> {
            openButton.setDisable(true);
            leaveButton.setDisable(true);
            dialogue.setVisible(true);
            dialogue.setManaged(true);
            continueButton.setVisible(true);
            continueButton.setManaged(true);
        };

        openButton.setOnAction(event -> {
            openBox(state);
            dialogue.setText(OPEN_DIALOGUE);
            finishChoice.run();
        });
        leaveButton.setOnAction(event -> {
            boolean feeCharged = absorbSuperposition(state);
            dialogue.setText(ABSORB_DIALOGUE + (feeCharged
                    ? " A $5 observation fee was charged."
                    : ""));
            finishChoice.run();
        });
        continueButton.setOnAction(event -> {
            if (onComplete != null) {
                onComplete.run();
            } else if (root.getParent() instanceof Pane parent) {
                parent.getChildren().remove(root);
            }
        });

        // Layout
        root.getChildren().addAll(
                header, story, plaque, openButton, leaveButton, dialogue, continueButton);
        return root;
    }

    private void openBox(GameState state) {
        state.changeHands(1);
        state.addCash(10);
        state.addOccurrenceStatus("+1 Hand (this round)", StatusDuration.ROUND);
        System.out.println("[QUANTUM BOX] Wave function collapsed: +1 Hand and +$10 Cash.");
    }

    private boolean absorbSuperposition(GameState state) {
        state.addBaseMult(2);
        state.addOccurrenceStatus("+2 Base Mult (this run)", StatusDuration.RUN);
        boolean feeCharged = ThreadLocalRandom.current().nextBoolean();
        if (feeCharged) {
            state.loseCash(5);
        }
        System.out.println("[QUANTUM BOX] Absorbed superposition: +2 Base Mult"
                + (feeCharged ? ", paid $5 observation fee." : "."));
        return feeCharged;
    }

    private Button createChoiceButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("occurrence-fragment");
        button.setWrapText(true);
        configureOccurrenceButton(button);
        button.setPrefWidth(500);
        button.setMaxWidth(500);
        return button;
    }
}
