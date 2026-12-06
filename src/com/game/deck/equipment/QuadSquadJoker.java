package com.game.deck.equipment;

import com.game.deck.engine.ScoringContext;
import com.game.deck.model.PokerHand;

/*
 * QuadSquadJoker rewards four-of-a-kind hands.
 * It adds a large flat Mult bonus when the evaluated hand type is Four of a Kind.
 */
public class QuadSquadJoker extends Joker {
    private static final double QUAD_MULT = 20.0;

    // Creates The Quad Squad Joker.
    public QuadSquadJoker() {
        // (name, description, assetName, shopCost, sellValue)
        super("The Quad Squad",
                "+20 Mult for Four of a Kind",
                "joker_6", 8, 6);
    }

    @Override
    protected void applyBaseEffect(ScoringContext ctx) {
        if (ctx.getHandType() == PokerHand.FOUR_OF_A_KIND) {
            ctx.addMult(QUAD_MULT);
        }
    }
}
