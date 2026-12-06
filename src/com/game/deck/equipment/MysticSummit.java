package com.game.deck.equipment;

import com.game.deck.engine.ScoringContext;

public class MysticSummit extends Joker {
    // Creates a Mystic Summit.
    public MysticSummit() {
        // [TWEAK SCORE VALUES HERE]
        super("Mystic Summit", "+15 Mult when there are no discards remaining", "joker_2", 10, 4);
    }

    //[JOKER ABILITIES HERE]
    @Override
    // Applies this Joker's base scoring effect.
    protected void applyBaseEffect(ScoringContext ctx) {
        // [TWEAK SCORE VALUES HERE]
        // This Joker's effect is to add 15 Mult when there are no discards remaining.
        if (ctx.hasNoDiscardsRemaining()) {
            ctx.addMult(15.0);
        }
    }
}
