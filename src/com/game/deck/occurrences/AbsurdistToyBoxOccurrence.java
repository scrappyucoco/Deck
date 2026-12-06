package com.game.deck.occurrences;

import com.game.deck.equipment.TarotCards;
import com.game.deck.model.GameState;
import com.game.deck.model.GameState.StatusDuration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class AbsurdistToyBoxOccurrence extends Occurrence {
    private static final String GENTLE_DIALOGUE =
            "The box purrs happily and spits out a fresh Tarot card along with extra discard momentum.";
    private static final String GAMBLE_SUCCESS_DIALOGUE =
            "COINS AND CHIPS FLY EVERYWHERE! The box loves a little violence!";
    private static final String GAMBLE_FAILURE_DIALOGUE =
            "OUCH! The box clamps down on your fingers! You lose $5 and a Discard!";

    public AbsurdistToyBoxOccurrence() {
        super("Absurdist Toy Box",
                "A grinning mechanical jester offers a surprise if you pat its head or smack it hard.");
    }

    @Override
    public void execute(GameState state) {
        System.out.println("[OCCURRENCE] A mechanical jester toy box asks for a pat or a smack.");
    }

    @Override
    public void onPass(GameState state) {
        resolveGentleChoice(state);
    }

    @Override
    public void onFail(GameState state) {
        resolveGamble(state);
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
        Label header = new Label("A SURPRISE IN THE TOY BOX");
        header.getStyleClass().add("occurrence-title");
        header.setStyle("-fx-text-fill: #ffd700;");

        Label description = new Label(
                "A brightly painted mechanical jester toy box drops onto the table, grinning wide.");
        description.getStyleClass().add("occurrence-prompt");
        description.setWrapText(true);
        description.setMaxWidth(700);

        Label dialogue = new Label("\"Pat my head gently or smack me hard for a surprise!\"");
        dialogue.getStyleClass().add("occurrence-description");
        dialogue.setWrapText(true);
        dialogue.setMaxWidth(700);

        // Buttons
        Button gentleButton = createChoiceButton("Pat Gently");
        Button smackButton = createChoiceButton("Smack Hard!");
        Button continueButton = new Button("Continue to Round");
        continueButton.getStyleClass().add("btn-primary");
        configureOccurrenceButton(continueButton);
        continueButton.setVisible(false);
        continueButton.setManaged(false);

        // Result
        Runnable finishChoice = () -> {
            gentleButton.setDisable(true);
            smackButton.setDisable(true);
            continueButton.setVisible(true);
            continueButton.setManaged(true);
        };

        gentleButton.setOnAction(event -> {
            boolean tarotAdded = resolveGentleChoice(state);
            dialogue.setText(GENTLE_DIALOGUE + (tarotAdded
                    ? ""
                    : " Your Tarot slots are full, so the card could not be added."));
            finishChoice.run();
        });
        smackButton.setOnAction(event -> {
            GambleOutcome outcome = resolveGamble(state);
            dialogue.setText(outcome.success
                    ? GAMBLE_SUCCESS_DIALOGUE
                    : GAMBLE_FAILURE_DIALOGUE);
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
                header, description, dialogue, gentleButton, smackButton, continueButton);
        return root;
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

    private boolean resolveGentleChoice(GameState state) {
        state.addExtraDiscard(1);
        state.addOccurrenceStatus("+1 Discard (this round)", StatusDuration.ROUND);
        List<TarotCards> tarotOffers = TarotCards.createShopOffers(1);
        if (tarotOffers.isEmpty()) {
            throw new IllegalStateException("No Tarot cards are registered for the toy box reward.");
        }
        TarotCards reward = tarotOffers.get(0);
        boolean added = state.addTarotCard(reward);
        System.out.println("[ABSURDIST TOY BOX] Pat gently: +1 Discard, Tarot="
                + reward.getName() + ", added=" + added + ".");
        return added;
    }

    private GambleOutcome resolveGamble(GameState state) {
        if (ThreadLocalRandom.current().nextInt(100) < 70) {
            state.addCash(20);
            state.addBaseChips(15);
            state.addOccurrenceStatus("+15 Base Chips (this run)", StatusDuration.RUN);
            System.out.println("[ABSURDIST TOY BOX] Jackpot: +$20 Cash and +15 Base Chips.");
            return new GambleOutcome(true);
        }

        state.loseCash(5);
        state.changeDiscards(-1);
        state.addOccurrenceStatus("-1 Discard (this round)", StatusDuration.ROUND);
        System.out.println("[ABSURDIST TOY BOX] The box bites: -$5 Cash and -1 Discard.");
        return new GambleOutcome(false);
    }

    private static final class GambleOutcome {
        private final boolean success;

        private GambleOutcome(boolean success) {
            this.success = success;
        }
    }
}
