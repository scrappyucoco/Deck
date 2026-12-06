package com.game.deck.equipment;

import com.game.deck.engine.ScoringContext;
public class FourFingers extends Joker {
    private int MinimumOfCards = 4;

    public FourFingers() {
        // [WEAK SCORE VALUES HERE]
        //(name, description, assetName, shopCost, sellValue)
        super("Four Fingers", "Straight and Flush can be made with 4 cards", "joker_3", 7, 5);
    }

    public int GetMinimumOfCards(){
        return MinimumOfCards;
    }

    //[JOKER ABILITIES HERE - Change if you wanna add more]
    @Override
    protected void applyBaseEffect(ScoringContext ctx) {}
}
