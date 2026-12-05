package com.game.deck.equipment;

/**
 * Contains the Item source type for the Deck game.
 * This source file participates in the modular Deck application.
 */

import com.game.deck.engine.ScoringContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/*
 * Item is the equipment extension base for Joker socket effects.
 * Joker owns and triggers Items; concrete Items mutate ScoringContext through
 * onJokerTrigger(), keeping equipment behavior separate from model entities.
 */
public abstract class Item {
    private static final List<Supplier<? extends Item>> AVAILABLE_ITEM_FACTORIES = List.of(
        EgoRelic::new,
        PolishedGem::new,
        ShatteredTablet::new
            // Register concrete items here, for example: MyItem::new
    );
    private static final Random SHOP_RANDOM = new Random();
    
    private final String name;
    private final String description;
    private final ItemRarity rarity;
    private final boolean consumable;
    private final String assetPath;
    private int shopCost;
    private int sellValue;

    public Item(String name, String description, ItemRarity rarity, boolean consumable, String assetName){
        this(name, description, rarity, consumable, assetName, 3, 2);
    }

    /**
     * Performs the item operation.
     */
    public Item(String name, String description, ItemRarity rarity, boolean consumable, String assetName, int shopCost, int sellValue) {
        this.name = name;
        this.description = description;
        this.rarity = rarity;
        this.consumable = consumable;
        this.assetPath = "assets/items/" + assetName + ".png";
        this.shopCost = shopCost;
        this.sellValue = sellValue;
    }

    // --- ITEM EXTENSION CONTRACT ---
    // Socket a concrete Item with joker.socketItem(new MyItem()); implement
    // onJokerTrigger(ScoringContext) to define its effect.
    /**
     * Performs the o\1 \2oke\1 \2rigger operation.
     */
    public abstract void onJokerTrigger(ScoringContext ctx);
    /**
     * Performs the ge\1 \2rigge\1 \2ultiplier operation.
     */
    public int getTriggerMultiplier() { return 1; }

    /**
     * Performs the ge\1 \2ame operation.
     */
    public String getName() { return name; }
    /**
     * Performs the ge\1 \2escription operation.
     */
    public String getDescription() { return description; }
    /**
     * Performs the ge\1 \2arity operation.
     */
    public ItemRarity getRarity() { return rarity; }
    /**
     * Performs the i\1 \2onsumable operation.
     */
    public boolean isConsumable() { return consumable; }
    /**
     * Performs the ge\1 \2sse\1 \2ath operation.
     */
    public String getAssetPath() { return assetPath; }
    /**
     * Returns this Item's individual purchase price.
     */
    public int getShopCost() { return shopCost;}
    /**
     * Returns this Item's individual resale value.
     */
    public int getSellValue() { return sellValue;}
    
    /**
     * Creates up to maxOffers distinct shop instances from the registered pool.
     * Shuffling the complete pool gives every registered factory equal odds.
     */
    public static List<Item> createShopOffers(int maxOffers) {
        if (AVAILABLE_ITEM_FACTORIES.isEmpty()) {
            throw new IllegalStateException("The Item shop pool cannot be empty.");
        }
        if (maxOffers < 1) {
            throw new IllegalArgumentException("The shop must request at least one offer.");
        }

        List<Supplier<? extends Item>> shuffledFactories =
                new ArrayList<>(AVAILABLE_ITEM_FACTORIES);
        Collections.shuffle(shuffledFactories, SHOP_RANDOM);

        int offerCount = Math.min(maxOffers, shuffledFactories.size());
        List<Item> offers = new ArrayList<>(offerCount);
        for (int i = 0; i < offerCount; i++) {
            Item offer = shuffledFactories.get(i).get();
            offers.add(offer);
            System.out.println("[SHOP] RNG offer " + (i + 1) + "/" + offerCount
                    + ": " + offer.getName());
        }
        return List.copyOf(offers);
    }
}
