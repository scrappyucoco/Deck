package com.game.deck.engine;

import com.game.deck.model.Card;
import com.game.deck.model.GameState;
import com.game.deck.model.PokerHand;
import com.game.deck.model.Rank;
import com.game.deck.model.Suit;
import com.game.deck.equipment.Joker;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

 // ScoringContext is the mutable Engine for one hand score.
 // ScoringEngine, Joker, and Item implementations mutate or set it in pipeline order. 
 // It also exposes cash operations so Jokers and other effects can modify it if you want.

public class ScoringContext {
    private final long originalBaseChips;
    private final double originalBaseMult;
    private long baseChips;
    private double baseMult;
    private long chips;
    private double mult;
    private final PokerHand handType;
    private final GameState gameState;
    private final boolean preview;
    private final List<Card> playedCards;
    private final List<Card> scoringCards;
    private final Map<Joker, Double> cappedJokerMult = new IdentityHashMap<>();

    // Creates a scoring context.
    public ScoringContext(long baseChips, double baseMult) {
        this(baseChips, baseMult, null, null, false, List.of());
    }

    // Creates a scoring context option.
    public ScoringContext(
            long baseChips,
            double baseMult,
            PokerHand handType,
            GameState gameState,
            boolean preview
    ) {
        this(baseChips, baseMult, handType, gameState, preview, List.of());
    }

    // Creates a scoring context another option.
    public ScoringContext(
            long baseChips,
            double baseMult,
            PokerHand handType,
            GameState gameState,
            boolean preview,
            List<Card> playedCards
    ) {
        this(baseChips, baseMult, handType, gameState, preview, playedCards, playedCards);
    }

    // Creates a scoring context with the cards that contribute to the evaluated hand.
    public ScoringContext(
            long baseChips,
            double baseMult,
            PokerHand handType,
            GameState gameState,
            boolean preview,
            List<Card> playedCards,
            List<Card> scoringCards
    ) {
        this.originalBaseChips = baseChips;
        this.originalBaseMult = baseMult;
        this.baseChips = baseChips;
        this.baseMult = baseMult;
        this.chips = baseChips;
        this.mult = baseMult;
        this.handType = handType;
        this.gameState = gameState;
        this.preview = preview;
        this.playedCards = playedCards == null ? List.of() : List.copyOf(playedCards);
        this.scoringCards = scoringCards == null ? List.of() : List.copyOf(scoringCards);
    }

    // Adds chips.
    public void addChips(long amount) {
        // [CHIP MODIFIERS]
        long previous = chips;
        chips += amount;
        System.out.printf("[SCORING] Chips %d -> %d (%+d)%n", previous, chips, amount);
    }

    // Subtracts Chips from the current score calculation, clamped at zero.
    public void subtractChips(long amount) {
        if (amount < 0) throw new IllegalArgumentException("Chip loss cannot be negative");
        addChips(-Math.min(amount, chips));
    }

    // Adds mult.
    public void addMult(double amount) {
        // [MULTIPLIER MODIFIERS]
        double previous = mult;
        mult += amount;
        System.out.printf("[SCORING] Mult %.2f -> %.2f (%+.2f)%n", previous, mult, amount);
    }

    // Adds Joker multiplier while enforcing a per-context contribution cap.
    public void addJokerMultCapped(Joker joker, double amount, double cap) {
        if (joker == null) {
            throw new IllegalArgumentException("Joker cannot be null");
        }
        if (amount < 0 || cap < 0) {
            throw new IllegalArgumentException("Joker multiplier and cap must be non-negative");
        }
        double alreadyAdded = cappedJokerMult.getOrDefault(joker, 0.0);
        double added = Math.min(amount, Math.max(0, cap - alreadyAdded));
        if (added > 0) {
            cappedJokerMult.put(joker, alreadyAdded + added);
            addMult(added);
        }
    }

    // Subtracts Mult from the current score calculation, clamped at zero.
    public void subtractMult(double amount) {
        if (amount < 0) throw new IllegalArgumentException("Multiplier loss cannot be negative");
        addMult(-Math.min(amount, mult));
    }

    // Multiplies mult.
    public void multiplyMult(double factor) {
        double previous = mult;
        mult *= factor;
        System.out.printf("[SCORING] Mult %.2f -> %.2f (x%.2f)%n", previous, mult, factor);
    }

    // Multiplies chips.
    public void multiplyChips(double factor) {
        long previous = chips;
        chips = (long) (chips * factor);
        System.out.printf("[SCORING] Chips %d -> %d (x%.2f)%n", previous, chips, factor);
    }

    // Sets the chips.
    public void setChips(long value) {
        long previous = chips;
        chips = value;
        System.out.printf("[SCORING] Chips %d -> %d%n", previous, value);
    }

    // Sets the mult.
    public void setMult(double value) {
        double previous = mult;
        mult = value;
        System.out.printf("[SCORING] Mult %.2f -> %.2f%n", previous, value);
    }

    // [TWEAK SCORE VALUES HERE]
    // These methods let a Joker change hand base values without erasing
    // played-card bonuses, call them from modifyHand() before card scoring.
    // Sets the base chips.
    public void setBaseChips(long value) {
        long previous = baseChips;
        baseChips = value;
        chips += value - previous;
        System.out.printf("[SCORING] Base Chips %d -> %d%n", previous, value);
    }

    // Adds base chips.
    public void addBaseChips(long amount) {
        setBaseChips(baseChips + amount);
    }

    // Sets the base mult.
    public void setBaseMult(double value) {
        double previous = baseMult;
        if (previous == 0) {
            mult = value;
        } else {
            mult *= value / previous;
        }
        baseMult = value;
        System.out.printf("[SCORING] Base Mult %.2f -> %.2f%n", previous, value);
    }

    // Adds base mult.
    public void addBaseMult(double amount) {
        setBaseMult(baseMult + amount);
    }

    // [RUN ECONOMY]
    // Economy calls mutate/set and stuff to GameState only during scoring;
    // previews expose the same API but never change the live run.
    // Adds cash.
    public void addCash(int amount) {
        if (gameState == null || preview) {
            System.out.println("[ECONOMY PREVIEW] Cash change " + formatAmount(amount));
            return;
        }
        gameState.addCash(amount);
    }

    // Deducts cash.
    public boolean deductCash(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Cash deduction cannot be negative");
        }
        if (gameState == null || preview) {
            System.out.println("[ECONOMY PREVIEW] Cash deduction " + formatAmount(-amount));
            return true;
        }
        return gameState.deductCash(amount);
    }

    //Getters
    // Returns whether this scoring context is a preview.
    public boolean isPreview() { return preview; }
    // Returns the hand type.
    public PokerHand getHandType() { return handType; }
    // Returns the played cards.
    public List<Card> getPlayedCards() { return playedCards; }
    // Returns the cards contributing to the evaluated poker hand.
    public List<Card> getScoringCards() { return scoringCards; }

    // Returns the jokers.
    public List<Joker> getJokers(){
        return gameState.getOwnedJokers();
    }

    // Counts played cards matching the requested predicate.
    public int countPlayedCards(Suit suit) {
        if (suit == null) {
            return 0;
        }
        int count = 0;
        for (Card card : playedCards) {
            if (card != null && card.getSuit() == suit) {
                count++;
            }
        }
        return count;
    }

    // Returns whether the played cards contain the requested suit.
    public boolean hasPlayedSuit(Suit suit) {
        return countPlayedCards(suit) > 0;
    }

    // Returns all cards played in the current scoring context.
    public boolean allPlayedCards(Suit suit) {
        return !playedCards.isEmpty() && countPlayedCards(suit) == playedCards.size();
    }

    // Counts played cards matching the requested predicate.
    public int countPlayedCards(Rank rank) {
        if (rank == null) {
            return 0;
        }
        int count = 0;
        for (Card card : playedCards) {
            if (card != null && card.getRank() == rank) {
                count++;
            }
        }
        return count;
    }

    // Returns whether the played cards contain the requested rank.
    public boolean hasPlayedRank(Rank rank) {
        return countPlayedCards(rank) > 0;
    }

    // Returns all cards played in the current scoring context.
    public boolean allPlayedCards(Rank rank) {
        return !playedCards.isEmpty() && countPlayedCards(rank) == playedCards.size();
    }

    // Returns the base chips.
    public long getBaseChips() { return baseChips; }
    // Returns the base mult.
    public double getBaseMult() { return baseMult; }
    // Returns the original base chips.
    public long getOriginalBaseChips() { return originalBaseChips; }
    // Returns the original base mult.
    public double getOriginalBaseMult() { return originalBaseMult; }

    // Calculates the final score total.
    public long calculateTotal() {
        // The game formula is always final chips multiplied by final mult.
        long total = Math.max(0, (long) (chips * mult));
        System.out.printf("[SCORING] Total = %d chips x %.2f mult = %d%n", chips, mult, total);
        return total;
    }

    // Returns the chips.
    public long getChips() { return chips; }
    // Returns the mult.
    public double getMult() { return mult; }

    private static String formatAmount(int amount) {
        return amount >= 0 ? "+" + amount : Integer.toString(amount);
    }
}
