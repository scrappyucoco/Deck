package com.game.deck.equipment;

import com.game.deck.engine.ScoringContext;
import com.game.deck.model.Rank;

/*
 * RoyaltyJoker rewards face-card hands.
 * It counts every played Jack, Queen, and King, then adds Mult per face card.
 */
public class RoyaltyJoker extends Joker {
    private static final double MULT_PER_FACE_CARD = 4.0;

    // Creates The Royalty Joker.
    public RoyaltyJoker() {
        // (name, description, assetName, shopCost, sellValue)
        super("The Royalty",
                "+4 Mult for each played face card (Jack, Queen, King)",
                "joker_4", 6, 4);
    }

    @Override
    protected void applyBaseEffect(ScoringContext ctx) {
        int faceCards = ctx.countPlayedCards(Rank.JACK)
                + ctx.countPlayedCards(Rank.QUEEN)
                + ctx.countPlayedCards(Rank.KING);

        if (faceCards > 0) {
            ctx.addMult(faceCards * MULT_PER_FACE_CARD);
        }
    }
}
