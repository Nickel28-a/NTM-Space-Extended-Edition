package com.hbmspace.compat.recipes;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * CE-style crystallizer recipe. Extended only stores input, acid and output, so duration,
 * productivity and the acid requirement are dropped.
 */
public class SpaceCrystallizerRecipe {

    final ItemStack output;
    final int duration;
    float productivity = 1F;

    public SpaceCrystallizerRecipe(Block output, int duration) {
        this(new ItemStack(output), duration);
    }

    public SpaceCrystallizerRecipe(Item output, int duration) {
        this(new ItemStack(output), duration);
    }

    public SpaceCrystallizerRecipe(ItemStack output, int duration) {
        this.output = output;
        this.duration = duration;
    }

    public SpaceCrystallizerRecipe prod(float productivity) {
        this.productivity = productivity;
        return this;
    }

    public SpaceCrystallizerRecipe setReq(int amount) {
        return this;
    }
}
