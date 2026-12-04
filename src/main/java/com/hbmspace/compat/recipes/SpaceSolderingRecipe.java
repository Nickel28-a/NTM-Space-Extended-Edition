package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import net.minecraft.item.ItemStack;

/** CE-style soldering recipe, mirroring the fields the recipe data reads back. */
public class SpaceSolderingRecipe {

    public final RecipesCommon.AStack[] toppings;
    public final RecipesCommon.AStack[] pcb;
    public final RecipesCommon.AStack[] solder;
    public final net.minecraftforge.fluids.FluidStack fluid;
    public final ItemStack output;
    public final int duration;
    public final long consumption;

    public SpaceSolderingRecipe(ItemStack output, int duration, long consumption,
                                RecipesCommon.AStack[] toppings, RecipesCommon.AStack[] pcb, RecipesCommon.AStack[] solder) {
        this(output, duration, consumption, null, toppings, pcb, solder);
    }

    public SpaceSolderingRecipe(ItemStack output, int duration, long consumption,
                                com.hbm.inventory.fluid.FluidStack fluid,
                                RecipesCommon.AStack[] toppings, RecipesCommon.AStack[] pcb, RecipesCommon.AStack[] solder) {
        this.output = output;
        this.duration = duration;
        this.consumption = consumption;
        this.fluid = FluidConvert.toForge(fluid);
        this.toppings = toppings;
        this.pcb = pcb;
        this.solder = solder;
    }
}
