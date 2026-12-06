package com.game.deck.engine;

import com.game.deck.equipment.Joker;
import com.game.deck.model.Card;
import com.game.deck.model.Enchantment;
import com.game.deck.model.GameState;
import com.game.deck.model.PokerHand;
import java.util.ArrayList;
import java.util.List;

// BasePokerEngine is the Engine scorer smth.
// It evaluates played cards without mutating jokers or bonuses state;

public final class BasePokerEngine {
    private BasePokerEngine() {
    }
     // ScoreResult ithe engine for the labels and stuff.
     // It separates hand-base chips from played-card chips so the View can
     // show score without reaching into ScoringContext.

    public static final class ScoreResult {
        public final PokerHand handType;
        public final long baseChips;
        public final long cardChips;
        public final long totalChips;
        public final double mult;
        public final long finalScore;

    // Creates a score.
        public ScoreResult(PokerHand handType, long baseChips, long cardChips, double mult) {
            this.handType = handType;
            this.baseChips = baseChips;
            this.cardChips = cardChips;
            this.totalChips = baseChips + cardChips;
            this.mult = mult;
            this.finalScore = (long) (totalChips * mult);
        }
    }

    // Evaluates and scores the played cards.
    public static ScoreResult evaluateAndScore(List<Card> playedCards) {
        return evaluateAndScore(playedCards, null);
    }

    // Evaluates and scores the played cards.
    public static ScoreResult evaluateAndScore(List<Card> playedCards, GameState gameState) {
        // --- NORMALIZATION ---
        if (playedCards == null || playedCards.isEmpty()) {
            return new ScoreResult(PokerHand.HIGH_CARD, 0, 0, 0);
        }
        List<Joker> activeJokers = (gameState == null) ? List.of() : gameState.getOwnedJokers();
        List<Card> validCards = new ArrayList<>();
        for (Card card : playedCards) {
            if (card != null) {
                validCards.add(card);
            }
        }
        if (validCards.isEmpty()) {
            return new ScoreResult(PokerHand.HIGH_CARD, 0, 0, 0);
        }

        PokerEvaluator.HandEvaluation evaluation =
                PokerEvaluator.evaluate(validCards, activeJokers);
        PokerHand handType = evaluation.handType();
        List<Card> scoringCards = evaluation.scoringCards();
        long startingBaseChips = Math.max(
                0,
                handType.getChips() + (gameState == null ? 0 : gameState.getBaseChipsModifier()));
        double startingBaseMult = handType.getMult()
                + (gameState == null ? 0 : gameState.getBaseMultModifier());
        ScoringContext context = new ScoringContext(
                startingBaseChips, startingBaseMult, handType, gameState, true, validCards, scoringCards);
        if (activeJokers != null) {
            for (Joker joker : activeJokers) {
                if (joker != null) {
                    joker.modifyHand(context);
                }
            }
        }
        for (Card card : validCards) {
            if (card.isDebuffed()) {
                continue;
            }
            if (scoringCards.contains(card) || card.getEnchantment() == Enchantment.STONE) {
                context.addChips(card.getChipValue());
            }
            // [EXTENSION: CARD ENCHANTMENTS]
            // Add preview-only handling here for a new Enchantment enum value;
            // mirror the authoritative behavior in ScoringEngine afterward.
            if (card.getEnchantment() == Enchantment.BONUS) {
                context.addChips(30);
            } else if (card.getEnchantment() == Enchantment.MULT) {
                context.addMult(4);
            } else if (card.getEnchantment() == Enchantment.GLASS) {
                context.multiplyMult(2.0);
            }
        }
        // [CUSTOMIZATION: ADD NEW JOKERS HERE]
        // Preview registered Joker instances with joker.preview(context); do not
        // call evaluate() here because previews must not consume socket items.
        if (activeJokers != null) {
            for (Joker joker : activeJokers) {
                if (joker != null) {
                    joker.preview(context);
                }
            }
        }

        return new ScoreResult(
                handType,
                context.getBaseChips(),
                context.getChips() - context.getBaseChips(),
                context.getMult()
        );
    }
}
