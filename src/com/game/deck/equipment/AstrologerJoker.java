package com.game.deck.equipment;

import com.game.deck.engine.ScoringContext;
import com.game.deck.model.Card;
import com.game.deck.model.Enchantment;

/*
 * AstrologerJoker rewards cards with Enchantments that work when played.
 * Steel, Gold, Stone, Wild, and NONE do not qualify.
 */
public class AstrologerJoker extends Joker {
    private static final double MULT_PER_ENCHANTED_CARD = 3.0;

    // Creates The Astrologer Joker.
    public AstrologerJoker() {
        // (name, description, assetName, shopCost, sellValue)
        super("The Astrologer",
                "+3 Mult for each played card with a Bonus, Mult, Glass, or Lucky Enchantment",
                "joker_5", 6, 4);
    }

    @Override
    protected void applyBaseEffect(ScoringContext ctx) {
        int qualifyingCards = 0;
        for (Card card : ctx.getPlayedCards()) {
            if (card != null && isScoringEnchantment(card.getEnchantment())) {
                qualifyingCards++;
            }
        }

        if (qualifyingCards > 0) {
            ctx.addMult(qualifyingCards * MULT_PER_ENCHANTED_CARD);
        }
    }

    private static boolean isScoringEnchantment(Enchantment enchantment) {
        return switch (enchantment) {
            case BONUS, MULT, GLASS, LUCKY -> true;
            default -> false;
        };
    }
}
