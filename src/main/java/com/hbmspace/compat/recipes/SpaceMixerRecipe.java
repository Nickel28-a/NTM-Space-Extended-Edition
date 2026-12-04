package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;

/** CE-style mixer recipe builder, consumed by {@link SpaceMixer}. */
public class SpaceMixerRecipe {

    final int amount;
    final int duration;
    com.hbm.inventory.fluid.FluidStack fluid1;
    com.hbm.inventory.fluid.FluidStack fluid2;
    RecipesCommon.AStack solid;

    public SpaceMixerRecipe(int amount, int duration) {
        this.amount = amount;
        this.duration = duration;
    }

    public SpaceMixerRecipe setStack1(com.hbm.inventory.fluid.FluidStack stack) {
        this.fluid1 = stack;
        return this;
    }

    public SpaceMixerRecipe setStack2(com.hbm.inventory.fluid.FluidStack stack) {
        this.fluid2 = stack;
        return this;
    }

    public SpaceMixerRecipe setSolid(RecipesCommon.AStack stack) {
        this.solid = stack;
        return this;
    }
}
