package com.game.deck.occurrences;

import com.game.deck.equipment.Item;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class KingOfJunkOccurrence extends Occurrence {
    private static final String TRIBUTE_RESULT =
            "The King of Junk accepts your coins! Your base multiplier is permanently enhanced.";
    private static final String RUMMAGE_RESULT =
            "You trade away a discard to dig through the trash, pulling out cash and a useful item!";

    public KingOfJunkOccurrence() {
        super("King of Junk",
                "A raccoon wearing a rusted soda-can crown rules from a throne of discarded playing cards and empty cans.");
    }

    @Override
    public void execute(GameState state) {
        System.out.println("[OCCURRENCE] The King of Junk squeaks: "
                + "\"One deckbuilder's garbage is another's strategic triumph!\"");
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

        Label header = new Label("THE KING OF JUNK");
        header.getStyleClass().add("occurrence-title");

        Label story = new Label(
                "A raccoon wearing a rusted soda-can crown sits atop a throne of discarded playing "
                        + "cards and empty cans. He squeaks proudly: "
                        + "\"One deckbuilder's garbage is another's strategic triumph!\"");
        story.getStyleClass().add("occurrence-prompt");
        story.setWrapText(true);
        story.setMaxWidth(700);

        Button tributeButton = createChoiceButton("Pay Royal Tribute - $5");
        tributeButton.setDisable(state.getCash() < 5);
        StackPane tributeChoice = wrapDisabledButtonWithTooltip(
                tributeButton, "You need $5 to pay the royal tribute.");

        Button rummageButton = createChoiceButton(
                "Rummage Through Garbage");

        rummageButton.setDisable(state.getOwnedItems().size() >= state.getMaxItems());
        StackPane rummageChoice = wrapDisabledButtonWithTooltip(
                rummageButton, "Your item slots are full; make room before rummaging.");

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

        tributeButton.setOnAction(event -> {
            try {
                state.spendCash(5);
                state.addBaseMult(1);
                state.addOccurrenceStatus("+1 Base Mult (this run)", StatusDuration.RUN);
                dialogue.setText(TRIBUTE_RESULT);
                finishChoice(tributeButton, rummageButton, dialogue, continueButton);
            } catch (InvalidGameActionException exception) {
                dialogue.setText(exception.getMessage());
                dialogue.setVisible(true);
                dialogue.setManaged(true);
                tributeButton.setDisable(state.getCash() < 5);
            }
        });

        rummageButton.setOnAction(event -> {
            if (state.getOwnedItems().size() >= state.getMaxItems()) {
                dialogue.setText("Your item slots are full. Make room before choosing to rummage.");
                dialogue.setVisible(true);
                dialogue.setManaged(true);
                rummageButton.setDisable(true);
                return;
            }

            Item reward = Item.createRandomConsumableItem();
            state.changeDiscards(-1);
            state.addOccurrenceStatus("-1 Discard (this round)", StatusDuration.ROUND);
            state.addCash(8);
            if (!state.addItem(reward)) {
                throw new IllegalStateException(
                        "Could not add the randomly selected consumable item to the inventory.");
            }
            dialogue.setText(RUMMAGE_RESULT + " You found " + reward.getName() + ".");
            finishChoice(tributeButton, rummageButton, dialogue, continueButton);
        });

        continueButton.setOnAction(event -> {
            if (onComplete != null) {
                onComplete.run();
            } else if (root.getParent() instanceof Pane parent) {
                parent.getChildren().remove(root);
            }
        });

        root.getChildren().addAll(header, story, tributeChoice, rummageChoice,
                dialogue, continueButton);
        return root;
    }

    private StackPane wrapDisabledButtonWithTooltip(Button button, String message) {
        StackPane wrapper = new StackPane(button);
        wrapper.setMaxWidth(500);
        wrapper.setPickOnBounds(true);
        if (button.isDisabled()) {
            button.setMouseTransparent(true);
            Tooltip.install(wrapper, new Tooltip(message));
        }
        return wrapper;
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

    private void finishChoice(Button tributeButton, Button rummageButton,
            Label dialogue, Button continueButton) {
        tributeButton.setDisable(true);
        rummageButton.setDisable(true);
        dialogue.setVisible(true);
        dialogue.setManaged(true);
        continueButton.setVisible(true);
        continueButton.setManaged(true);
    }
}
