package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import net.minecraft.item.ItemStack;

/** CE-style arc welder recipe builder, consumed by {@link SpaceArcWelder}. */
public class SpaceArcWelderRecipe {

    final ItemStack output;
    final int duration;
    final long consumption;
    net.minecraftforge.fluids.FluidStack fluid;
    final RecipesCommon.AStack[] ingredients;

    public SpaceArcWelderRecipe(ItemStack output, int duration, long consumption, com.hbm.inventory.fluid.FluidStack fluid,
                                RecipesCommon.AStack... ingredients) {
        this(output, duration, consumption, ingredients);
        this.fluid = FluidConvert.toForge(fluid);
    }

    public SpaceArcWelderRecipe(ItemStack output, int duration, long consumption, RecipesCommon.AStack... ingredients) {
        this.output = output;
        this.duration = duration;
        this.consumption = consumption;
        this.ingredients = ingredients == null ? new RecipesCommon.AStack[0] : ingredients;
    }
}
