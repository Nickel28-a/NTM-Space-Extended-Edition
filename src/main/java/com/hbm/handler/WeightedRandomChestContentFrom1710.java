package com.hbm.handler;

import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandom;

/**
 * Compatibility stub for CE's loot table entry class (removed in Extended together with the 1.7.10
 * chest content API it was modelled after).
 */
public class WeightedRandomChestContentFrom1710 extends WeightedRandom.Item {

    public ItemStack theItemId;
    public int theMinimumChanceToGenerateItem;
    public int theMaximumChanceToGenerateItem;

    public WeightedRandomChestContentFrom1710(ItemStack stack, int min, int max, int weight) {
        super(weight);
        this.theItemId = stack;
        this.theMinimumChanceToGenerateItem = min;
        this.theMaximumChanceToGenerateItem = max;
    }
}
