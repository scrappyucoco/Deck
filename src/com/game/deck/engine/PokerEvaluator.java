package com.game.deck.engine;

/**
 * Contains the PokerEvaluator source type for the Deck game.
 * This source file participates in the modular Deck application.
 */

import com.game.deck.equipment.FourFingers;
import com.game.deck.equipment.Joker;
import com.game.deck.model.*;
import java.util.*;

// PokerEvaluator classifies played cards and returns the hand's scoring cards.
// ScoringEngine applies chips, multipliers, held effects, and Jokers.
public class PokerEvaluator {
    // Holds the detected hand type and an immutable list of cards that form it.
    public record HandEvaluation(PokerHand handType, List<Card> scoringCards) {
        public HandEvaluation {
            Objects.requireNonNull(handType, "handType");
            scoringCards = List.copyOf(scoringCards);
        }
    }

    public static HandEvaluation evaluate(List<Card> playedCards) {
        return evaluate(playedCards, List.of());
    }

    public static HandEvaluation evaluate(List<Card> playedCards, List<Joker> activeJokers) {
        // --- HAND CLASSIFICATION ---
        if (playedCards == null || playedCards.isEmpty()) {
            return new HandEvaluation(PokerHand.HIGH_CARD, List.of());
        }

        int minimumOfCards = getMinimumOfCards(activeJokers);
        Map<Rank, Integer> rankCounts = new HashMap<>();
        Map<Suit, Integer> suitCounts = new HashMap<>();

        for (Card card : playedCards) {
            // Stone cards contribute chips but do not participate in hand identity.
            if (card.getEnchantment() != Enchantment.STONE) {
                rankCounts.put(card.getRank(), rankCounts.getOrDefault(card.getRank(), 0) + 1);
                suitCounts.put(card.getSuit(), suitCounts.getOrDefault(card.getSuit(), 0) + 1);
                if(card.getEnchantment() == Enchantment.WILD){
                    for(Suit suit: Suit.values()){
                        if(suit != card.getSuit())
                            suitCounts.put(suit, suitCounts.getOrDefault(suit, 0) + 1);
                    }
                }
            }
        }

        boolean isFlush = isFlush(playedCards, suitCounts, minimumOfCards);
        boolean isStraight = isStraight(playedCards, minimumOfCards);
        List<Card> straightFlushCards =
                findStraightFlushCards(playedCards, minimumOfCards);

        PokerHand handType;
        if (rankCounts.containsValue(5)) {
            handType = isFlush ? PokerHand.FLUSH_FIVE : PokerHand.FIVE_OF_A_KIND;
        } else if (isFlush && rankCounts.containsValue(3) && rankCounts.containsValue(2)) {
            handType = PokerHand.FLUSH_HOUSE;
        } else if (!straightFlushCards.isEmpty()) {
            handType = PokerHand.STRAIGHT_FLUSH;
        } else if (rankCounts.containsValue(4)) {
            handType = PokerHand.FOUR_OF_A_KIND;
        } else if (rankCounts.containsValue(3) && rankCounts.containsValue(2)) {
            handType = PokerHand.FULL_HOUSE;
        } else if (isFlush) {
            handType = PokerHand.FLUSH;
        } else if (isStraight) {
            handType = PokerHand.STRAIGHT;
        } else if (rankCounts.containsValue(3)) {
            handType = PokerHand.THREE_OF_A_KIND;
        } else {
            int pairCount = 0;
            for (int count : rankCounts.values()) {
                if (count == 2) {
                    pairCount++;
                }
            }
            if (pairCount == 2) {
                handType = PokerHand.TWO_PAIR;
            } else if (pairCount == 1) {
                handType = PokerHand.PAIR;
            } else {
                handType = PokerHand.HIGH_CARD;
            }
        }

        return new HandEvaluation(
                handType,
                getScoringCards(playedCards, rankCounts, handType, minimumOfCards,
                        straightFlushCards));
    }

    private static List<Card> getScoringCards(
            List<Card> cards,
            Map<Rank, Integer> rankCounts,
            PokerHand handType,
            int minimumOfCards,
            List<Card> straightFlushCards
    ) {
        return switch (handType) {
            case HIGH_CARD -> highestRankCard(cards);
            case PAIR -> cardsWithRankCount(cards, rankCounts, 2);
            case TWO_PAIR -> cardsWithRankCount(cards, rankCounts, 2);
            case THREE_OF_A_KIND -> cardsWithRankCount(cards, rankCounts, 3);
            case FOUR_OF_A_KIND -> cardsWithRankCount(cards, rankCounts, 4);
            case STRAIGHT -> findStraightCards(cards, minimumOfCards);
            case FLUSH -> findFlushCards(cards, minimumOfCards);
            case STRAIGHT_FLUSH -> straightFlushCards;
            default -> List.copyOf(cards);
        };
    }

    private static List<Card> highestRankCard(List<Card> cards) {
        Card highest = null;
        for (Card card : cards) {
            if (card.getEnchantment() != Enchantment.STONE
                    && (highest == null
                            || card.getRank().getValue() > highest.getRank().getValue())) {
                highest = card;
            }
        }
        return highest == null ? List.of() : List.of(highest);
    }

    private static List<Card> cardsWithRankCount(
            List<Card> cards,
            Map<Rank, Integer> rankCounts,
            int count
    ) {
        List<Card> scoringCards = new ArrayList<>();
        for (Card card : cards) {
            if (card.getEnchantment() != Enchantment.STONE
                    && rankCounts.getOrDefault(card.getRank(), 0) == count) {
                scoringCards.add(card);
            }
        }
        return List.copyOf(scoringCards);
    }

    private static List<Card> findStraightFlushCards(List<Card> cards, int minimumOfCards) {
        if (cards.size() < minimumOfCards) {
            return List.of();
        }
        for (Suit suit : Suit.values()) {
            List<Card> suitedCards = new ArrayList<>();
            for (Card card : cards) {
                if (card.getEnchantment() != Enchantment.STONE
                        && (card.getSuit() == suit || card.getEnchantment() == Enchantment.WILD)) {
                    suitedCards.add(card);
                }
            }
            List<Card> straightCards = findStraightCards(suitedCards, minimumOfCards);
            if (!straightCards.isEmpty()) {
                return straightCards;
            }
        }
        return List.of();
    }

    private static List<Card> findFlushCards(List<Card> cards, int minimumOfCards) {
        if (cards.size() < minimumOfCards) {
            return List.of();
        }
        List<Card> bestFlush = List.of();
        for (Suit suit : Suit.values()) {
            List<Card> suitedCards = new ArrayList<>();
            for (Card card : cards) {
                if (card.getEnchantment() != Enchantment.STONE
                        && (card.getSuit() == suit || card.getEnchantment() == Enchantment.WILD)) {
                    suitedCards.add(card);
                }
            }
            if (suitedCards.size() > bestFlush.size()) {
                bestFlush = suitedCards;
            }
        }
        if (bestFlush.size() < minimumOfCards) {
            return List.of();
        }
        return List.copyOf(bestFlush);
    }

    private static boolean isFlush(List<Card> cards, Map<Suit, Integer> suitCounts, int minimumOfCards) {
        System.out.println(suitCounts);
        if (cards.size() < minimumOfCards) return false;
        int maxSuit = 0;
        for (int count : suitCounts.values()) maxSuit = Math.max(maxSuit, count);
        return maxSuit >= minimumOfCards;
    }

    private static boolean isStraight(List<Card> cards, int minimumOfCards) {
        return !findStraightCards(cards, minimumOfCards).isEmpty();
    }

    private static List<Card> findStraightCards(List<Card> cards, int minimumOfCards) {
        if (cards.size() < minimumOfCards) {
            return List.of();
        }
        List<Integer> values = new ArrayList<>();
        for (Card c : cards) {
            if (c.getEnchantment() != Enchantment.STONE) {
                if (!values.contains(c.getRank().getValue())) values.add(c.getRank().getValue());
            }
        }
        Collections.sort(values);
        if (values.size() < minimumOfCards) {
            return List.of();
        }

        List<Integer> bestSequence = List.of();
        for (int start = 0; start < values.size();) {
            int end = start + 1;
            while (end < values.size() && values.get(end) == values.get(end - 1) + 1) {
                end++;
            }
            if (end - start >= minimumOfCards && end - start > bestSequence.size()) {
                bestSequence = new ArrayList<>(values.subList(start, end));
            }
            start = end;
        }

        if (values.contains(14)) {
            List<Integer> aceLowSequence = new ArrayList<>();
            aceLowSequence.add(14);
            for (int rank = 2; values.contains(rank); rank++) {
                aceLowSequence.add(rank);
            }
            if (aceLowSequence.size() >= minimumOfCards
                    && aceLowSequence.size() > bestSequence.size()) {
                bestSequence = aceLowSequence;
            }
        }
        return bestSequence.isEmpty() ? List.of() : cardsForRanks(cards, bestSequence);
    }

    private static List<Card> cardsForRanks(List<Card> cards, List<Integer> ranks) {
        List<Card> scoringCards = new ArrayList<>(ranks.size());
        for (int rank : ranks) {
            Card matchingCard = null;
            for (Card card : cards) {
                if (card.getEnchantment() != Enchantment.STONE
                        && card.getRank().getValue() == rank) {
                    matchingCard = card;
                    break;
                }
            }
            if (matchingCard == null) {
                return List.of();
            }
            scoringCards.add(matchingCard);
        }
        return List.copyOf(scoringCards);
    }

    private static int getMinimumOfCards(List<Joker> activeJokers) {
        if (activeJokers == null) {
            return 5;
        }
        for(Joker joker: activeJokers){
            if(joker instanceof FourFingers){
                return ((FourFingers) joker).GetMinimumOfCards();
            }
        }
        return 5;
    }
}