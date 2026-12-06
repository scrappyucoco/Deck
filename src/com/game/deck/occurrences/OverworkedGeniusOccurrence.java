package com.game.deck.occurrences;

import com.game.deck.equipment.Joker;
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

public class OverworkedGeniusOccurrence extends Occurrence {
    private static final String LOGICAL_DIALOGUE =
            "The scholar sighs with relief! 'Rigorous proof wins the day!' He hands you research funding.";
    private static final String CHAOS_SUCCESS_DIALOGUE =
            "1 + 1 DOES EQUAL 3! Multipliers shatter reality!";
    private static final String CHAOS_FAILURE_DIALOGUE =
            "The math collapses on itself... You lose 1 Hand untangling the paradox.";

    public OverworkedGeniusOccurrence() {
        super("Overworked Genius",
                "A sleepy jester scholar needs help proving that 1 + 1 = 3 before his grant disappears.");
    }

    @Override
    public void execute(GameState state) {
        System.out.println("[OCCURRENCE] The overworked genius asks for help with his proof.");
    }

    @Override
    public void onPass(GameState state) {
        state.addCash(12);
        state.addBaseChips(10);
        state.addOccurrenceStatus("+10 Base Chips (run)", StatusDuration.RUN);
    }

    @Override
    public void onFail(GameState state) {
        resolveChaosChoice(state);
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
        Label header = new Label("THE GRANT EXPIRES SOON");
        header.getStyleClass().add("occurrence-title");
        header.setStyle("-fx-text-fill: #ffd700;");

        Label story = new Label(
                "A sleepy jester scholar stares at a chalkboard full of impossible equations. "
                        + "\"Please, help me prove that 1 + 1 = 3 before my grant money disappears!\"");
        story.getStyleClass().add("occurrence-prompt");
        story.setWrapText(true);
        story.setMaxWidth(700);

        // Label
        Label result = new Label();
        result.getStyleClass().add("occurrence-result");
        result.setWrapText(true);
        result.setMaxWidth(700);
        result.setVisible(false);
        result.setManaged(false);

        // Buttons
        Button logicalChoice = createChoiceButton("Correct His Calculus");
        Button chaosChoice = createChoiceButton("Agree with Broken Math");
        Button continueButton = new Button("Continue to Round");
        continueButton.getStyleClass().add("btn-primary");
        configureOccurrenceButton(continueButton);
        continueButton.setVisible(false);
        continueButton.setManaged(false);

        // Result
        Runnable finishChoice = () -> {
            logicalChoice.setDisable(true);
            chaosChoice.setDisable(true);
            result.setVisible(true);
            result.setManaged(true);
            continueButton.setVisible(true);
            continueButton.setManaged(true);
        };

        logicalChoice.setOnAction(event -> {
            onPass(state);
            result.setText(LOGICAL_DIALOGUE);
            finishChoice.run();
        });
        chaosChoice.setOnAction(event -> {
            ChaosOutcome outcome = resolveChaosChoice(state);
            result.setText(outcome.success
                    ? CHAOS_SUCCESS_DIALOGUE + (outcome.jokerAdded
                            ? " A random Joker joins your collection."
                            : " Your Joker slots are full, so none could be added.")
                    : CHAOS_FAILURE_DIALOGUE);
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
        root.getChildren().addAll(header, story, logicalChoice, chaosChoice, result, continueButton);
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

    private ChaosOutcome resolveChaosChoice(GameState state) {
        // Result
        if (ThreadLocalRandom.current().nextInt(100) < 70) {
            Joker reward = state.getRandomShopJoker();
            boolean jokerAdded = state.addJoker(reward);
            System.out.println("[OVERWORKED GENIUS] Chaos succeeds. Joker "
                    + reward.getName() + " added=" + jokerAdded + ".");
            return new ChaosOutcome(true, jokerAdded);
        }

        state.changeHands(-1);
        state.addOccurrenceStatus("-1 Hand (this round)", StatusDuration.ROUND);
        System.out.println("[OVERWORKED GENIUS] The paradox collapses. Lost 1 hand.");
        return new ChaosOutcome(false, false);
    }

    private static final class ChaosOutcome {
        private final boolean success;
        private final boolean jokerAdded;

        private ChaosOutcome(boolean success, boolean jokerAdded) {
            this.success = success;
            this.jokerAdded = jokerAdded;
        }
    }
}
