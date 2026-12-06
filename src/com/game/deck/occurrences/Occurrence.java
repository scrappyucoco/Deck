package com.game.deck.occurrences;

/**
 * Contains the Occurrence source type for the Deck game.
 * This source file participates in the modular Deck application.
 */

import com.game.deck.model.GameState;
import javafx.animation.ScaleTransition;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;
import javafx.util.Duration;

/*
 * Occurrence is the abstract contract for zero-cost pre-round events.
 * Concrete occurrences implement execute/onPass/onFail and mutate GameState;
 * controllers can trigger them without coupling event rules to JavaFX views.
 */
public abstract class Occurrence {
    private static final Random RANDOM = new Random();
    private static final List<Supplier<? extends Occurrence>> OCCURRENCE_POOL = List.of(
            MonologueTrial::new,
            CashWindfallOccurrence::new,
            PerfectShotOccurrence::new,
            OverworkedGeniusOccurrence::new,
            AbsurdistToyBoxOccurrence::new,
            QuantumBoxOccurrence::new
    );
    private final String title;
    private final String description;

    // Creates an occurrence.
    public Occurrence(String title, String description) {
        this.title = title;
        this.description = description;
    }

    // [HOOK: ADD CUSTOM OCCURRENCES/EVENTS]
    // Create class MyOccurrence extends Occurrence and implement these three
    // lifecycle methods, then invoke execute(state) from a round controller.
    // Executes this occurrence.
    public abstract void execute(GameState state);
    // Applies this occurrence's success effect.
    public abstract void onPass(GameState state);
    // Applies this occurrence's failure effect.
    public abstract void onFail(GameState state);

    // Returns whether this occurrence requires player interaction.
    public boolean isInteractive() { return false; }

    // Creates the occurrence view.
    public Node createView(GameState state, Runnable onComplete) { return null; }

    protected static void configureOccurrenceButton(Button button) {
        button.setCursor(Cursor.HAND);
        ScaleTransition hoverAnimation = new ScaleTransition(Duration.millis(120), button);
        button.hoverProperty().addListener((observable, wasHovered, isHovered) -> {
            hoverAnimation.setToX(isHovered ? 1.03 : 1);
            hoverAnimation.setToY(isHovered ? 1.03 : 1);
            hoverAnimation.playFromStart();
        });
    }

    // Creates random occurrence offers.
    public static List<Occurrence> createRandomOffers(int count) {
        if (count < 1) throw new IllegalArgumentException("Occurrence offer count must be positive");
        List<Supplier<? extends Occurrence>> pool = new ArrayList<>(OCCURRENCE_POOL);
        Collections.shuffle(pool, RANDOM);
        int offerCount = Math.min(count, pool.size());
        List<Occurrence> offers = new ArrayList<>(offerCount);
        for (int i = 0; i < offerCount; i++) {
            offers.add(pool.get(i).get());
        }
        return List.copyOf(offers);
    }

    // Returns the title.
    public String getTitle() { return title; }
    // Returns the description.
    public String getDescription() { return description; }
}
