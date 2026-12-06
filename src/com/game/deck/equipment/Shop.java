package com.game.deck.equipment;

//it's in here instead of a dedicated package so that the shop and its contents are siblings of the same package for convenience.

import com.game.deck.exception.InvalidGameActionException;
import com.game.deck.model.GameState;


public final class Shop {
    private Shop() {
    }

    // Purchases a Joker from the shop.
    public static boolean purchaseJoker(GameState state, Joker joker)
            throws InvalidGameActionException {
        // Pass any registered Joker instance; getShopCost() supplies its price.
        if (state == null) {
            throw new InvalidGameActionException("Cannot buy a Joker without an active game state.");
        }
        if (!state.isShopAccessible()) {
            throw new InvalidGameActionException("The shop is only available between rounds.");
        }
        if (joker == null) {
            throw new InvalidGameActionException("Cannot buy a null Joker.");
        }
        int cost = joker.getShopCost();
        if (state.getOwnedJokers().size() >= state.getMaxJokers()) {
            throw new InvalidGameActionException(
                    "Cannot buy " + joker.getName() + ": Joker slots are full ("
                            + state.getMaxJokers() + " maximum).");
        }
        state.spendCash(cost);

        if (!state.addJoker(joker)) {
            state.addCash(cost);
            throw new InvalidGameActionException(
                    "Could not add " + joker.getName() + " to the Joker slots; purchase refunded.");
        }
        System.out.println("[SHOP] Purchased " + joker.getName() + " for $" + cost + ".");
        return true;
    }

    // Purchases a Tarot card from the shop.
    public static boolean purchaseTarotCard(GameState state, TarotCards tarotCard)
            throws InvalidGameActionException {
        if (state == null) {
            throw new InvalidGameActionException(
                    "Cannot buy a Tarot card without an active game state.");
        }
        if (!state.isShopAccessible()) {
            throw new InvalidGameActionException("The shop is only available between rounds.");
        }
        if (tarotCard == null) {
            throw new InvalidGameActionException("Cannot buy a null Tarot card.");
        }
        if (state.getOwnedTarotCards().size() >= state.getMaxTarotCards()) {
            throw new InvalidGameActionException(
                    "Cannot buy " + tarotCard.getName() + ": consumable slots are full ("
                            + state.getMaxTarotCards() + " maximum).");
        }

        int cost = tarotCard.getShopCost();
        state.spendCash(cost);
        if (!state.addTarotCard(tarotCard)) {
            state.addCash(cost);
            throw new InvalidGameActionException(
                    "Could not add " + tarotCard.getName() + " to the consumable slots; purchase refunded.");
        }

        System.out.println("[SHOP] Purchased " + tarotCard.getName() + " for $" + cost + ".");
        return true;
    }

    // Purchases an item from the shop.
    public static boolean purchaseItem(GameState state, Item item)
            throws InvalidGameActionException {
        if (state == null) {
            throw new InvalidGameActionException(
                    "Cannot buy a Item without an active game state.");
        }
        if (!state.isShopAccessible()) {
            throw new InvalidGameActionException("The shop is only available between rounds.");
        }
        if (item == null) {
            throw new InvalidGameActionException("Cannot buy a null Item.");
        }
        if (state.getOwnedItems().size() >= state.getMaxItems()) {
            throw new InvalidGameActionException(
                    "Cannot buy " + item.getName() + ": consumable slots are full ("
                            + state.getMaxItems() + " maximum).");
        }

        int cost = item.getShopCost();
        state.spendCash(cost);
        if (!state.addItem(item)) {
            state.addCash(cost);
            throw new InvalidGameActionException(
                    "Could not add " + item.getName() + " to the consumable slots; purchase refunded.");
        }

        System.out.println("[SHOP] Purchased " + item.getName() + " for $" + cost + ".");
        return true;
    }
}
