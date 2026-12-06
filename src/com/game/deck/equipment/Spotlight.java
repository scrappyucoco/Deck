package com.game.deck.equipment;

import com.game.deck.engine.ScoringContext;
import com.game.deck.model.Card;
import com.game.deck.model.Rank;

public class Spotlight extends Joker {
    public Spotlight() {
        super("Spotlight", "+3 Mult per face card in the scoring hand (max +9)", "joker_1", 4, 3);
    }

    @Override
    protected void applyBaseEffect(ScoringContext ctx) {
        int faceCardCount = 0;
        for (Card card : ctx.getScoringCards()) {
            Rank rank = card.getRank();
            if (rank == Rank.JACK || rank == Rank.QUEEN || rank == Rank.KING) {
                faceCardCount++;
            }
        }
        ctx.addJokerMultCapped(this, faceCardCount * 3.0, 9.0);
    }
}
