package com.game.deck.equipment;

// This is the boilerplate code for the jokers, use this as template for the rest okay guys.

import com.game.deck.engine.ScoringContext;

public class RationalistJoker extends Joker {
    // Creates a Rationalist Joker.
    public RationalistJoker() {
        // [TWEAK SCORE VALUES HERE]
        // (name, description, assetName, shopCost, sellValue).
        super("The Rational", "+4 Mult when a hand is played", "joker_1", 4, 3);
    }

    //[JOKER ABILITIES HERE]
    @Override
    // Applies this Joker's base scoring effect.
    protected void applyBaseEffect(ScoringContext ctx) {
        // [TWEAK SCORE VALUES HERE]
        ctx.addMult(4.0);
    }
}
