package com.game.deck.model;

/**
 * Contains the Card source type for the Deck game.
 * This source file participates in the modular Deck application.
 */

import java.util.Objects;

/*
 * Card is the model entity for one playable card.
 * It owns immutable rank/suit identity plus mutable enchantment/debuff state.
 * The engine package reads its chip and modifier values, while views.CardNode
 * uses getAssetPath() and the display accessors to render the card.
 */
public class Card implements Comparable<Card> {
    private Rank rank;
    private Suit suit;
    private Enchantment enchantment;
    private boolean isDebuffed;

    // Creates a playing card.
    public Card(Rank rank, Suit suit) {
        this(rank, suit, Enchantment.NONE);
    }

    // Creates a playing card.
    public Card(Rank rank, Suit suit, Enchantment enchantment) {
        this.rank = Objects.requireNonNull(rank, "rank");
        this.suit = Objects.requireNonNull(suit, "suit");
        this.enchantment = Objects.requireNonNull(enchantment, "enchantment");
        this.isDebuffed = false;
    }

    // Returns this card's chip value.
    public int getChipValue() {
        // Debuffs suppress scoring; Stone replaces the normal rank chip value.
        if (isDebuffed) return 0;
        if (enchantment == Enchantment.STONE) return 50;
        return rank.getBaseChips();
    }

    // Returns the asset path.
    public String getAssetPath() {
        return "assets/cards/" + suit.getAssetName() + "_" + rank.getAssetName() + ".png";
    }

    // Returns the rank.
    public Rank getRank() { return rank; }
    // Returns the suit.
    public Suit getSuit() { return suit; }
    // Returns the enchantment.
    public Enchantment getEnchantment() { return enchantment; }
    // Sets the enchantment.
    public void setEnchantment(Enchantment enchantment) {
        this.enchantment = Objects.requireNonNull(enchantment, "enchantment");
    }
    // Sets the suit.
    public void setSuit(Suit suit){
        this.suit = Objects.requireNonNull(suit, "suit");
    }
    // Sets the rank.
    public void setRank(Rank rank){
        this.rank = Objects.requireNonNull(rank, "rank");
    }
    // Returns whether this card is debuffed.
    public boolean isDebuffed() { return isDebuffed; }
    // Sets whether this card is debuffed.
    public void setDebuffed(boolean debuffed) { isDebuffed = debuffed; }

    @Override
    // Compares this card with another card.
    public int compareTo(Card other) {
        // Sort high-to-low by rank, then use enum order for a stable suit order.
        Objects.requireNonNull(other, "other");
        int rankComparison = Integer.compare(other.rank.getValue(), rank.getValue());
        return rankComparison != 0 ? rankComparison : suit.compareTo(other.suit);
    }

    @Override
    // Returns a string representation of this card.
    public String toString() {
        String enhancement = enchantment != Enchantment.NONE ? " [" + enchantment.name() + "]" : "";
        return rank.getDisplayName() + " of " + suit.getDisplayName() + enhancement;
    }
}
