package com.game.deck.equipment;

/**
 * Contains the ShatteredTablet source type for the Deck game.
 * This source file participates in the modular Deck application.
 */

import com.game.deck.engine.ScoringContext;

/*
 * ShatteredTablet is a consumable Item that doubles accumulated chips once.
 * Joker removes consumable sockets after evaluation completes.
 */
public class ShatteredTablet extends Item {
    // Creates a Shattered Tablet.
    public ShatteredTablet() {
        super("Shattered Tablet", "Doubles Base Chips (Single-Use)", ItemRarity.RARE, true, "shattered_tablet");
    }

    @Override
    // Applies this item's Joker-trigger effect.
    public void onJokerTrigger(ScoringContext ctx) {
        ctx.multiplyChips(2.0);
        System.out.println("       [ITEM: Shattered Mirror] x2 Base Chips -> Consumed & Shattered!");
    }
}
