package com.game.deck.model;

import com.game.deck.equipment.Item;
import com.game.deck.equipment.Joker;
import com.game.deck.equipment.TarotCards;
import com.game.deck.exception.InvalidGameActionException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameState {
    // [TWEAK SCORE VALUES HERE]
    private static final long[] ANTE_TARGET_SCORES = {
            300, 800, 2_000, 5_000, 11_000, 20_000, 35_000, 50_000
    };
    private static final double ENDLESS_ANTE_SCALE = 1.75;

    private int ante;
    private int highestAnteReached;
    private long targetScore;
    private long currentScore;
    private long highestHandScore;
    private long highestRoundScore;
    private int handsRemaining;
    private int discardsRemaining;
    private int maxHandSize;
    private int roundHandSizeModifier;
    private int cash;
    private long totalCashAccumulated;
    private int baseChipsModifier;
    private double baseMultModifier;
    private boolean inSpecialChallenge;
    private boolean roundActive;
    private boolean gameOver;

    private final Deck deck;
    private final List<Map<String, String>> notifications = new ArrayList<>();
    private final List<Card> hand;
    private final List<Joker> ownedJokers;
    private final List<TarotCards> ownedTarotCards;
    private final List<Item> ownedItems;
    private final List<OccurrenceStatus> occurrenceStatuses = new ArrayList<>();
    private final List<Runnable> stateChangeListeners = new ArrayList<>();
    private static final int MAX_JOKERS = 3;
    private static final int MAX_TAROT_CARDS = 2;
    private static final int MAX_ITEMS = 6;

    public enum StatusDuration {
        ROUND,
        RUN
    }

    public record OccurrenceStatus(String description, StatusDuration duration) {
    }

    public GameState() {
        // [RUN INITIALIZATION]
        this.deck = new Deck();
        this.hand = new ArrayList<>();
        this.ownedJokers = new ArrayList<>();
        this.ownedTarotCards = new ArrayList<>();
        this.ownedItems = new ArrayList<>();
        this.maxHandSize = 8;
        startNewRun();
    }

    public void startNewRun() {
        this.ante = 1;
        this.cash = 4;
        this.totalCashAccumulated = 4;
        this.highestAnteReached = 0;
        this.highestHandScore = 0;
        this.highestRoundScore = 0;
        this.baseChipsModifier = 0;
        this.baseMultModifier = 0;
        this.inSpecialChallenge = false;
        this.roundActive = false;
        this.gameOver = false;
        this.roundHandSizeModifier = 0;
        this.maxHandSize = 8;
        this.handsRemaining = 0;
        this.discardsRemaining = 0;
        this.currentScore = 0;
        this.targetScore = getTargetScoreForAnte(ante);
        this.hand.clear();
        this.ownedJokers.clear();
        this.ownedTarotCards.clear();
        this.ownedItems.clear();
        this.occurrenceStatuses.clear();
        this.notifications.clear();
        deck.resetToStandardDeck();
        System.out.println("[STATE] New run ready: jokers and Tarots cleared, "
                + deck.totalCards() + " run cards available. Shop is open before the first round.");
        notifyStateChanged();
    }

    public void resetRun() {
        startNewRun();
    }

    public void startRound(long targetScore, int hands, int discards)
            throws InvalidGameActionException {
        // [ROUND LIFECYCLE]
        if (gameOver) {
            throw new InvalidGameActionException("Cannot start a round after the run has ended.");
        }
        if (targetScore < 0 || hands < 0 || discards < 0) {
            throw new InvalidGameActionException(
                    "Cannot start a round with negative values: target=" + targetScore
                            + ", hands=" + hands + ", discards=" + discards + ".");
        }
        this.targetScore = targetScore;
        this.highestAnteReached = Math.max(highestAnteReached, ante);
        this.currentScore = 0;
        this.handsRemaining = hands;
        this.discardsRemaining = discards;
        this.roundHandSizeModifier = 0;
        hand.clear();
        // Reuse the persistent master deck so permanent card modifications
        // survive across rounds and antes.
        deck.prepareForRound();
        refillHand();
        this.roundActive = true;
        System.out.println("[STATE] Round started: ante=" + ante + ", target=" + targetScore
                + ", hands=" + hands + ", discards=" + discards
                + ", runDeck=" + deck.totalCards());
        notifyStateChanged();
    }

    public void startNextRound() throws InvalidGameActionException {
        if (gameOver) {
            throw new InvalidGameActionException("Cannot advance after the run has ended.");
        }
        if (roundActive) {
            throw new InvalidGameActionException(
                    "Cannot start another round while the current round is active.");
        }
        ante++;
        try {
            startRound(getTargetScoreForAnte(ante), 4, 3);
        } catch (InvalidGameActionException exception) {
            ante--;
            throw exception;
        }
    }

    public void endRound() {
        // [ROUND END]
        int earned = 3 + handsRemaining;
        cash += earned;
        totalCashAccumulated += earned;
        roundHandSizeModifier = 0;
        occurrenceStatuses.removeIf(status -> status.duration() == StatusDuration.ROUND);
        // Drop the round hand so shop-phase Tarot or UI actions cannot reach
        // stale cards that were already returned to the run deck.
        hand.clear();
        roundActive = false;
        System.out.println("[STATE] Round ended. Hand cleared. Shop is now available.");
        notifyStateChanged();
    }

    public void refillHand() throws InvalidGameActionException {
        int needed = getMaxHandSize() - hand.size();
        if (needed > 0) {
            hand.addAll(deck.draw(needed));
            notifyStateChanged();
        }
    }

    public void playSelectedCards(List<Card> selected) throws InvalidGameActionException {
        // [PLAYER ACTIONS]
        if (gameOver) {
            throw new InvalidGameActionException("Cannot play cards after the run has ended.");
        }
        if (!roundActive) {
            throw new InvalidGameActionException("Cannot play cards while no round is active.");
        }
        if (handsRemaining <= 0) {
            throw new InvalidGameActionException("Cannot play cards: no hands remain in this round.");
        }
        List<Card> cardsToPlay = validCardsFromHand(selected, "play");
        hand.removeAll(cardsToPlay);
        deck.discard(cardsToPlay);
        handsRemaining--;
        System.out.println("[STATE] Played " + cardsToPlay.size() + " cards. Hands remaining=" + handsRemaining);
        notifyStateChanged();
    }

    // Throws InvalidGameActionException when the round is inactive, no discards remain,
    // or the selection is invalid or contains other than 1-5 cards from the hand.
    public void discardSelectedCards(List<Card> selected) throws InvalidGameActionException {
        if (gameOver) {
            throw new InvalidGameActionException("Cannot discard cards after the run has ended.");
        }
        if (!roundActive) {
            throw new InvalidGameActionException("Cannot discard cards while no round is active.");
        }
        if (discardsRemaining <= 0) {
            throw new InvalidGameActionException("Cannot discard cards: no discards remain in this round.");
        }
        List<Card> cardsToDiscard = validCardsFromHand(selected, "discard");
        hand.removeAll(cardsToDiscard);
        deck.discard(cardsToDiscard);
        discardsRemaining--;
        refillHand();
        System.out.println("[STATE] Discarded " + cardsToDiscard.size() + " cards. Discards remaining=" + discardsRemaining);
        notifyStateChanged();
    }

    public void addCash(int amount) {
        // [ECONOMY]
        this.cash += amount;
        if (amount > 0) {
            totalCashAccumulated += amount;
        }
        System.out.println("[STATE] Cash updated: +$" + amount + " | Current Balance: $" + this.cash);
        notifyStateChanged();
    }

    public boolean deductCash(int amount) {
        if (this.cash >= amount) {
            this.cash -= amount;
            System.out.println("[STATE] Cash deducted: -$" + amount + " | Remaining Balance: $" + this.cash);
            notifyStateChanged();
            return true;
        }
        System.out.println("[STATE] Insufficient funds! Needed $" + amount + " but only have $" + this.cash);
        return false;
    }

    // Removes cash without allowing the run balance to become negative.
    public void loseCash(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Cash loss cannot be negative");
        }
        deductCash(Math.min(amount, cash));
    }

    // Spends cash for a purchase and rejects the action when funds are short.
    // Optional scoring/occurrence effects continue to use deductCash().
    // @throws InvalidGameActionException when the amount is negative or the
    // current balance cannot cover it
    public void spendCash(int amount) throws InvalidGameActionException {
        if (amount < 0) {
            throw new InvalidGameActionException(
                    "Cannot spend a negative cash amount: $" + amount + ".");
        }
        if (cash < amount) {
            throw new InvalidGameActionException(
                    "Insufficient cash: need $" + amount + " but only have $" + cash + ".");
        }
        cash -= amount;
        System.out.println("[STATE] Cash spent: -$" + amount + " | Remaining Balance: $" + cash);
        notifyStateChanged();
    }

    public int getBaseChipsModifier() {
        return baseChipsModifier;
    }

    public void deductBaseChips(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Base chip deduction cannot be negative");
        }
        this.baseChipsModifier -= amount;
        System.out.println("[STATE] Base Chips deducted: -" + amount
                + " | Net Base Chip Modifier: " + this.baseChipsModifier);
        notifyStateChanged();
    }

    public void addBaseChips(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Base chip bonus cannot be negative");
        }
        this.baseChipsModifier += amount;
        System.out.println("[STATE] Base Chips added: +" + amount
                + " | Net Base Chip Modifier: " + this.baseChipsModifier);
        notifyStateChanged();
    }

    public double getBaseMultModifier() {
        return baseMultModifier;
    }

    public void addBaseMult(double amount) {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException("Base mult bonus must be finite and non-negative");
        }
        baseMultModifier += amount;
        System.out.println("[STATE] Base Mult added: +" + amount
                + " | Net Base Mult Modifier: " + baseMultModifier);
        notifyStateChanged();
    }

    // Pulls one random Joker instance from the global shop pool.
    public Joker getRandomShopJoker() {
        return Joker.createRandomJoker();
    }

    public int getAnte() { return ante; }
    public void setAnte(int ante) { this.ante = ante; }
    public int getCash() { return cash; }
    public long getTotalCashAccumulated() { return totalCashAccumulated; }
    public int getHighestAnteReached() { return highestAnteReached; }
    public long getHighestHandScore() { return highestHandScore; }
    public long getHighestRoundScore() { return highestRoundScore; }
    public int getHandsRemaining() { return handsRemaining; }
    public void useHand() { if (handsRemaining > 0) handsRemaining--; }
    public void resetHands() { this.handsRemaining = 4; }
    public int getDiscardsRemaining() { return discardsRemaining; }
    public void useDiscard() { if (discardsRemaining > 0) discardsRemaining--; }
    public void resetDiscards() { this.discardsRemaining = 3; }
    public void addExtraDiscard(int count) {
        this.discardsRemaining += count;
        notifyStateChanged();
    }

    public void changeDiscards(int amount) {
        discardsRemaining = Math.max(0, discardsRemaining + amount);
        notifyStateChanged();
    }

    public void changeHands(int amount) {
        handsRemaining = Math.max(0, handsRemaining + amount);
        notifyStateChanged();
    }

    public void changeRoundHandSize(int amount) throws InvalidGameActionException {
        if (!roundActive) {
            throw new InvalidGameActionException(
                    "Cannot change the round hand size while no round is active.");
        }
        if (maxHandSize + roundHandSizeModifier + amount < 1) {
            throw new InvalidGameActionException(
                    "Round hand size must remain at least 1.");
        }
        roundHandSizeModifier += amount;
        notifyStateChanged();
    }

    public List<OccurrenceStatus> getOccurrenceStatuses() {
        return Collections.unmodifiableList(occurrenceStatuses);
    }

    public void addOccurrenceStatus(String description, StatusDuration duration) {
        if (description == null || description.isBlank() || duration == null) {
            throw new IllegalArgumentException("Occurrence status requires a description and duration.");
        }
        occurrenceStatuses.add(new OccurrenceStatus(description, duration));
        notifyStateChanged();
    }

    public long getTargetScore() { return targetScore; }
    public long getCurrentScore() { return currentScore; }
    public int getMaxHandSize() { return maxHandSize + roundHandSizeModifier; }
    public void setMaxHandSize(int maxHandSize) throws InvalidGameActionException {
        if (maxHandSize < 1 || maxHandSize + roundHandSizeModifier < 1) {
            throw new InvalidGameActionException(
                    "Effective hand size must be at least 1 (requested " + maxHandSize + ").");
        }
        this.maxHandSize = maxHandSize;
        refillHand();
    }
    public void addScore(long points) {
        // [SCORE STATE]
        if (points < 0) {
            throw new IllegalArgumentException("Score cannot be negative");
        }
        long previousScore = currentScore;
        this.currentScore += points;
        highestHandScore = Math.max(highestHandScore, points);
        highestRoundScore = Math.max(highestRoundScore, currentScore);
        if (roundActive && handsRemaining == 0 && currentScore < targetScore) {
            gameOver = true;
        }
        System.out.println("[STATE] Score changed: " + previousScore + " -> " + currentScore
                + " (+" + points + ")");
        notifyStateChanged();
    }

    // Removes score, clamped at zero, for negative occurrence outcomes.
    public void loseScore(long points) {
        if (points < 0) {
            throw new IllegalArgumentException("Score loss cannot be negative");
        }
        currentScore = Math.max(0, currentScore - points);
        notifyStateChanged();
    }
    public boolean isRoundWon() { return currentScore >= targetScore; }
    public boolean isGameOver() { return gameOver; }
    public long getCurrentBlindTarget() { return targetScore; }
    public void setCurrentBlindTarget(long target) {
        if (target < 0) {
            throw new IllegalArgumentException("Target cannot be negative");
        }
        this.targetScore = target;
    }

    public static long getTargetScoreForAnte(int ante) {
        if (ante < 1) {
            throw new IllegalArgumentException("Ante must be at least 1");
        }
        if (ante <= ANTE_TARGET_SCORES.length) {
            return ANTE_TARGET_SCORES[ante - 1];
        }
        double scaledTarget = ANTE_TARGET_SCORES[ANTE_TARGET_SCORES.length - 1]
                * Math.pow(ENDLESS_ANTE_SCALE, ante - ANTE_TARGET_SCORES.length);
        return scaledTarget >= Long.MAX_VALUE ? Long.MAX_VALUE : Math.round(scaledTarget);
    }
    // Returns an unmodifiable view of the current hand. Ordering changes go
    // through the sortHandByRank() and sortHandBySuit() domain methods.
    public List<Card> getHand() { return Collections.unmodifiableList(hand); }

    // Sorts the hand high-to-low by rank using Card's natural ordering.
    public void sortHandByRank() {
        hand.sort(Comparator.naturalOrder());
        System.out.println("[STATE] Hand sorted by rank: " + hand);
    }

    public void sortHandBySuit() {
        hand.sort((first, second) -> {
            int suitComparison = first.getSuit().compareTo(second.getSuit());
            return suitComparison != 0 ? suitComparison : first.compareTo(second);
        });
        System.out.println("[STATE] Hand sorted by suit: " + hand);
    }

    // Permanently removes a card from the run deck and the active hand.
    // Supports destruction effects such as Glass shatters and the Hanged Man.
    // @return true when the card belonged to the run deck
    public boolean removeCardFromRun(Card card) throws InvalidGameActionException {
        if (card == null) {
            throw new InvalidGameActionException("Cannot destroy a null card.");
        }
        boolean removedFromDeck = deck.removeCardFromRun(card);
        boolean removedFromHand = hand.remove(card);
        System.out.println("[STATE] Card removal: " + card + " | handRemoved="
                + removedFromHand + " | runDeckRemoved=" + removedFromDeck);
        return removedFromDeck;
    }
    public Deck getDeck() { return deck; }
    public boolean isRoundActive() { return roundActive; }
    public boolean isShopAccessible() { return !roundActive; }
    public int getMaxJokers() { return MAX_JOKERS; }
    public int getMaxTarotCards() { return MAX_TAROT_CARDS; }
    public int getMaxItems() { return MAX_ITEMS; }
    public List<Joker> getOwnedJokers() {
        return Collections.unmodifiableList(ownedJokers);
    }

    public List<TarotCards> getOwnedTarotCards() {
        return Collections.unmodifiableList(ownedTarotCards);
    }

    public List<Item> getOwnedItems() {
        return Collections.unmodifiableList(ownedItems);
    }

    public boolean addTarotCard(TarotCards tarotCard) {
        if (tarotCard == null || ownedTarotCards.size() >= MAX_TAROT_CARDS) {
            return false;
        }
        ownedTarotCards.add(tarotCard);
        System.out.println("[TAROT] Added " + tarotCard.getName() + " to consumable slot "
                + ownedTarotCards.size() + "/" + MAX_TAROT_CARDS);
        notifyStateChanged();
        return true;
    }

    public boolean useTarotCard(TarotCards tarotCard, List<Card> selectedCards)
            throws InvalidGameActionException {
        if (tarotCard == null) {
            throw new InvalidGameActionException("Cannot use a null Tarot card.");
        }
        if (!ownedTarotCards.contains(tarotCard)) {
            throw new InvalidGameActionException(
                    "Tarot card is not owned and cannot be used: " + tarotCard.getName() + ".");
        }
        // TarotCards validates its targets and throws before applying any
        // mutation, so an invalid selection never consumes the consumable.
        System.out.println("[TAROT] Attempting " + tarotCard.getName() + " with "
                + (selectedCards == null ? 0 : selectedCards.size()) + " selected card(s).");
        tarotCard.use(this, selectedCards);
        ownedTarotCards.remove(tarotCard);
        System.out.println("[TAROT] Used " + tarotCard.getName() + ".");
        notifyStateChanged();
        return true;
    }

    public boolean addJoker(Joker joker) {
        // [CUSTOMIZATION: ADD NEW JOKERS HERE]
        // Register a concrete Joker instance with addJoker(new MyJoker()) from
        // Shop or another controller; ownedJokers is the active slot list.
        if (joker == null || ownedJokers.size() >= MAX_JOKERS) {
            return false;
        }
        ownedJokers.add(joker);
        System.out.println("[JOKER] Added " + joker.getName() + " to slot " + ownedJokers.size() + "/" + MAX_JOKERS);
        notifyStateChanged();
        return true;
    }

    public boolean addItem(Item item) {
        if (item == null || ownedItems.size() >= MAX_ITEMS) {
            return false;
        }
        ownedItems.add(item);
        System.out.println("[ITEM] Added " + item.getName() + " to consumable slot "
                + ownedItems.size() + "/" + MAX_ITEMS);
        notifyStateChanged();
        return true;
    }

    public boolean sellJoker(Joker joker, int sellValue) {
        if (joker == null || sellValue < 0 || !ownedJokers.remove(joker)) {
            return false;
        }
        addCash(sellValue);
        System.out.println("[JOKER] Sold " + joker.getName() + " for $" + sellValue + ".");
        return true;
    }

    public boolean sellJoker(Joker joker) {
        return joker != null && sellJoker(joker, joker.getSellValue());
    }

    public boolean sellTarotCard(TarotCards tarotCards, int sellValue) {
        if (tarotCards == null || sellValue < 0 || !ownedTarotCards.remove(tarotCards)) {
            return false;
        }
        addCash(sellValue);
        System.out.println("[JOKER] Sold " + tarotCards.getName() + " for $" + sellValue + ".");
        return true;
    }

    public boolean sellTarotCard(TarotCards tarotCards) {
        return tarotCards != null && sellTarotCard(tarotCards, tarotCards.getSellValue());
    }

    public boolean sellItem(Item item, int sellValue) {
        if (item == null || sellValue < 0 || !ownedItems.remove(item)) {
            return false;
        }
        addCash(sellValue);
        System.out.println("[ITEM] Sold " + item.getName() + " for $" + sellValue + ".");
        return true;
    }

    public boolean sellItem(Item item) {
        return item != null && sellItem(item, item.getSellValue());
    }

    public void moveJoker(Joker joker, int targetIndex) {
        // Reordering changes left-to-right Stage 4 trigger order.
        int sourceIndex = ownedJokers.indexOf(joker);
        if (sourceIndex < 0) {
            return;
        }
        int boundedIndex = Math.max(0, Math.min(targetIndex, ownedJokers.size() - 1));
        if (sourceIndex == boundedIndex) {
            return;
        }
        ownedJokers.remove(sourceIndex);
        ownedJokers.add(boundedIndex, joker);
        System.out.println("[JOKER] Reordered " + joker.getName() + " to slot " + (boundedIndex + 1));
        notifyStateChanged();
    }

    public void socketItemToJoker(Item item, Joker joker)
        throws InvalidGameActionException{
        if(joker.socketItem(item)){
            ownedItems.remove(ownedItems.indexOf(item));
        }
        else{
            throw new InvalidGameActionException(joker.getName() + " already full");
        }
    }

    public void unSocketItemFromJoker(Item item, Joker joker){
        if(joker.unSocketItem(item)){
            ownedItems.add(item);
        }
    }

    // Registers a listener invoked whenever run state mutates (cash, chips,
    // Jokers, hand, or round resources) so bound views can update in real time.
    public void addStateChangeListener(Runnable listener) {
        if (listener != null && !stateChangeListeners.contains(listener)) {
            stateChangeListeners.add(listener);
        }
    }

    public void removeStateChangeListener(Runnable listener) {
        stateChangeListeners.remove(listener);
    }

    private void notifyStateChanged() {
        for (Runnable listener : List.copyOf(stateChangeListeners)) {
            listener.run();
        }
    }
    public boolean isInSpecialChallenge() { return inSpecialChallenge; }
    public void setInSpecialChallenge(boolean active) { this.inSpecialChallenge = active; }

    // Validates a selected hand subset for a play or discard action.
    // @throws InvalidGameActionException when the selection is null, empty,
    // larger than 5, contains null/duplicate cards, or contains a card
    // that is not currently in the hand
    private List<Card> validCardsFromHand(List<Card> selected, String action)
            throws InvalidGameActionException {
        if (selected == null || selected.isEmpty()) {
            throw new InvalidGameActionException(
                    "Cannot " + action + " cards: select between 1 and 5 cards.");
        }
        if (selected.size() > 5) {
            throw new InvalidGameActionException(
                    "Cannot " + action + " " + selected.size() + " cards: the maximum is 5.");
        }
        List<Card> validCards = new ArrayList<>();
        for (Card card : selected) {
            if (card == null) {
                throw new InvalidGameActionException(
                        "Cannot " + action + " a null card.");
            }
            if (!hand.contains(card)) {
                throw new InvalidGameActionException(
                        "Cannot " + action + " " + card + " because it is not in your hand.");
            }
            if (validCards.contains(card)) {
                throw new InvalidGameActionException(
                        "Cannot " + action + " the same card more than once: " + card + ".");
            }
            validCards.add(card);
        }
        return validCards;
    }

    public void addNotification(String header, String message, String asset){
        Map<String, String> notify = new HashMap<>();
        notify.put("header", header);
        notify.put("message", message);
        notify.put("asset", asset);
        this.notifications.add(notify);
    }

    public List<Map<String, String>> getNotifications(){
        return notifications;
    }
}
