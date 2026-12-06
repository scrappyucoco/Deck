package com.game.deck.occurrences;

import com.game.deck.model.GameState;
import com.game.deck.model.GameState.StatusDuration;

public class RandomEvent extends Occurrence {
    public RandomEvent() {
        super("Chance Encounter", "A mysterious event alters your upcoming round.");
    }

    @Override
    public void execute(GameState state) {
        // Event
        double roll = Math.random();
        System.out.println("\n=== [POST-ROUND OCCURRENCE: RANDOM EVENT] ===");
        // Result
        if (roll > 0.5) {
            state.addCash(10);
            System.out.println("[EVENT RESULT] Windfall! Gained +$10 Cash.");
        } else {
            state.addExtraDiscard(1);
            state.addOccurrenceStatus("+1 Discard (this round)", StatusDuration.ROUND);
            System.out.println("[EVENT RESULT] Tactical Foresight! Granted +1 Extra Discard.");
        }
    }

    @Override public void onPass(GameState state) {}
    @Override public void onFail(GameState state) {}
}
