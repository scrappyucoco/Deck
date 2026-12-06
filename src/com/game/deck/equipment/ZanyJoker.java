package com.game.deck.equipment;

import com.game.deck.engine.ScoringContext;
import com.game.deck.model.Card;
import com.game.deck.model.Enchantment;
import com.game.deck.model.PokerHand;
import com.game.deck.model.Rank;
import java.util.HashMap;
import java.util.Map;

public class ZanyJoker extends Joker {
    // Creates a Zany Joker.
    public ZanyJoker() {
        // [TWEAK SCORE VALUES HERE]
        // (name, description, assetName, shopCost, sellValue).
        super("Zany Joker", "+12 Mult when played hand contains a Three of a Kind", "joker_2", 5, 4);
    }

    //[JOKER ABILITIES HERE]
    @Override
    // Applies this Joker's base scoring effect.
    protected void applyBaseEffect(ScoringContext ctx) {
        // [TWEAK SCORE VALUES HERE]
        if (containsThreeOfAKind(ctx)) {
            ctx.addMult(12.0);
        }
    }

    // A hand "contains" a Three of a Kind when any rank appears at least three
    // times, so this also triggers for Full House and Four or Five of a Kind.
    private boolean containsThreeOfAKind(ScoringContext ctx) {
        if (ctx.getHandType() == PokerHand.THREE_OF_A_KIND) {
            return true;
        }

        Map<Rank, Integer> rankCounts = new HashMap<>();
        for (Card card : ctx.getPlayedCards()) {
            if (card == null || card.getEnchantment() == Enchantment.STONE) {
                continue;
            }
            int count = rankCounts.merge(card.getRank(), 1, Integer::sum);
            if (count >= 3) {
                return true;
            }
        }
        return false;
    }
}

