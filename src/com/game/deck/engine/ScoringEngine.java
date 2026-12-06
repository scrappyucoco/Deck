package com.game.deck.engine;

import com.game.deck.equipment.Joker;
import com.game.deck.model.*;
import java.util.List;
import java.util.Random;
 // ScoringEngine is the Engine implementation of the score pipeline.
 // It connects model cards/GameState with equipment.
 // Joker effects and equipment. Item sockets, preserving left-to-right activation trigger order.

public class ScoringEngine {
    private static final Random rand = new Random();

    // Calculates the score.
    public static long calculateScore(
            List<Card> playedCards,
            List<Card> heldInHand,
            List<Joker> activeJokers,
            GameState gameState
    ) {
        if (playedCards == null || playedCards.isEmpty()) {
            System.out.println("[SCORE] No cards were played; score is 0.");
            return 0;
        }
        PokerEvaluator.HandEvaluation evaluation =
                PokerEvaluator.evaluate(playedCards, activeJokers);
        PokerHand handType = evaluation.handType();
        List<Card> scoringCards = evaluation.scoringCards();
        long startingBaseChips = Math.max(
                0,
                handType.getChips() + (gameState == null ? 0 : gameState.getBaseChipsModifier()));
        double startingBaseMult = handType.getMult()
                + (gameState == null ? 0 : gameState.getBaseMultModifier());
        ScoringContext ctx = new ScoringContext(
                startingBaseChips, startingBaseMult, handType, gameState, false, playedCards, scoringCards);

        System.out.println("\n------------------------------------------------------------");
        System.out.println("[PARSER LOG] Hand Evaluated: " + handType.getDisplayName() +
                           " (Lvl " + handType.getLevel() + ") | Base Chips: " + ctx.getChips() + " | Base Mult: " + ctx.getMult());

        // [PRE-SCORING]
        // [TWEAK SCORE VALUES HERE]
        // PokerHand owns base values, change its enum entries or level scaling.
        System.out.println("[STAGE 1] Executing Pre-Scoring Triggers...");
        for (Joker joker : activeJokers) {
            if (joker != null) {
                joker.modifyHand(ctx);
            }
        }

        // [PLAYED CARDS]
        System.out.println("[STAGE 2] Scoring Played Cards (Left-to-Right)...");
        for (Card card : playedCards) {
            if (!card.isDebuffed()) {
                if (scoringCards.contains(card) || card.getEnchantment() == Enchantment.STONE) {
                    long cardChips = card.getChipValue();
                    ctx.addChips(cardChips);
                    String chipType = card.getEnchantment() == Enchantment.STONE
                            ? "Stone Chips" : "Rank Chips";
                    System.out.println("  -> Scored: " + card + " (+" + cardChips
                            + " " + chipType + ")");
                }

                // [CARD ENCHANTMENTS]
                switch(card.getEnchantment()){
                    case BONUS:
                        ctx.addChips(30);
                        gameState.addNotification("BONUS CARD", "+30 CHIPS", card.getAssetPath());
                        System.out.println("     [Enchantment] Bonus Card -> +30 Chips");
                        break;

                    case MULT:
                        ctx.addMult(4);
                        gameState.addNotification("MULT CARD", "+4 MULT", card.getAssetPath());
                        System.out.println("     [Enchantment] Mult Card -> +4 Mult");
                        break;

                    case GLASS:
                        ctx.multiplyMult(2.0);
                        gameState.addNotification("GLASS CARD", "x2 MULT", card.getAssetPath());
                        System.out.println("     [Enchantment] Glass Card -> x2 Mult");
                        break;

                    case LUCKY:
                        if(rand.nextInt(1, 6) == 1){
                            ctx.addMult(20);
                            gameState.addNotification("LUCKY CARD", "+20 MULT", card.getAssetPath());
                            System.out.println("     [Enchantment] Lucky Card -> +20 Mult");
                        }
                        if(rand.nextInt(1, 16) == 1){
                            ctx.addCash(20);
                            gameState.addNotification("LUCKY CARD", "+$20 CASH", card.getAssetPath());
                            System.out.println("     [Enchantment] Lucky Card -> +$20 Cash");
                        }
                        break;

                    default: break;
                }
            }
        }
        // Mostly debugging areas to know the exact calc
        // [HELD-IN-HAND EFFECTS]
        System.out.println("[STAGE 3] Evaluating Held Cards in Hand...");
        for (Card card : heldInHand) {
            if (card.getEnchantment() == Enchantment.STEEL) {
                ctx.multiplyMult(1.5);
                System.out.println("  -> Held Steel Card: " + card + " -> x1.5 Mult");
            } else if (card.getEnchantment() == Enchantment.GOLD) {
                gameState.addCash(3);
                System.out.println("  -> Held Gold Card: " + card + " -> +$3 End-of-Round Gold");
            }
        }

        // [JOKERS AND SOCKETS]
        System.out.println("[STAGE 4] Executing Jokers & Socketed Items (Left-to-Right)...");
        for (int i = 0; i < activeJokers.size(); i++) {
            Joker joker = activeJokers.get(i);
            System.out.println("  -> Triggering Joker #" + (i + 1) + ": " + joker.getName());
            joker.evaluate(ctx);
        }

        // [ADD CUSTOM OCCURRENCES/EVENTS]
        long finalScore = ctx.calculateTotal();
        System.out.println("[SCORE TRACE SUMMARY] Final Chips: " + ctx.getChips() + " | Final Mult: " + String.format("%.2f", ctx.getMult()) + " = TOTAL SCORE: " + finalScore);
        System.out.println("------------------------------------------------------------\n");

        return finalScore;
    }
}
