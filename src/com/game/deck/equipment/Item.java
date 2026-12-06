package com.game.deck.equipment;

import com.game.deck.engine.ScoringContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public abstract class Item {
    private static final List<Supplier<? extends Item>> AVAILABLE_ITEM_FACTORIES = List.of(
        EgoRelic::new,
        PolishedGem::new,
        ShatteredTablet::new
        // Register items here the same as any module, for example: MyItem::new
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

    // Creates an item.
    public Item(String name, String description, ItemRarity rarity, boolean consumable, String assetName, int shopCost, int sellValue) {
        this.name = name;
        this.description = description;
        this.rarity = rarity;
        this.consumable = consumable;
        this.assetPath = "assets/items/" + assetName + ".png";
        this.shopCost = shopCost;
        this.sellValue = sellValue;
    }

    // [ITEM EXTENSION CONTRACT]
    // Socket a concrete Item with joker.socketItem(new MyItem()); implement
    // onJokerTrigger(ScoringContext) to define its effect.
    // Applies this item's Joker-trigger effect.
    public abstract void onJokerTrigger(ScoringContext ctx);
    // Returns the trigger multiplier.
    public int getTriggerMultiplier() { return 1; }

    // Returns the name.
    public String getName() { return name; }
    // Returns the description.
    public String getDescription() { return description; }
    // Returns the rarity.
    public ItemRarity getRarity() { return rarity; }
    // Returns whether this item is consumable.
    public boolean isConsumable() { return consumable; }
    // Returns the asset path.
    public String getAssetPath() { return assetPath; }
     // Returns this Item's individual purchase price.
    public int getShopCost() { return shopCost;}
    // Returns this Item's individual resale value.
    public int getSellValue() { return sellValue;}
    
    // Creates up to maxOffers distinct shop instances from the registered pool.
    // Shuffling the complete pool gives every registered factory equal odds.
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

    public static Item createRandomConsumableItem() {
        List<Supplier<? extends Item>> shuffledFactories =
                new ArrayList<>(AVAILABLE_ITEM_FACTORIES);
        Collections.shuffle(shuffledFactories, SHOP_RANDOM);

        for (Supplier<? extends Item> factory : shuffledFactories) {
            Item item = factory.get();
            if (item.isConsumable()) {
                return item;
            }
        }
        throw new IllegalStateException("No consumable Items are registered.");
    }
}
