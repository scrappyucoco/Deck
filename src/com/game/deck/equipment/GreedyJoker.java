package com.game.deck.equipment;

import com.game.deck.engine.ScoringContext;
import com.game.deck.model.Suit;

public class GreedyJoker extends Joker {
    // Creates a Greedy Joker.
    public GreedyJoker() {
        // [TWEAK SCORE VALUES HERE]
        //(name, description, assetName, shopCost, sellValue)
        super("The Greedy", "+5 Mult when a Diamond Suit is played", "joker_2", 4, 3);
    }

    //[JOKER ABILITIES HERE]
    @Override
    // Applies this Joker's base scoring effect.
    protected void applyBaseEffect(ScoringContext ctx) {
        // [TWEAK SCORE VALUES HERE]
        if (ctx.hasPlayedSuit(Suit.DIAMONDS)) {
            ctx.addMult(5.0);
        }
    }
}
