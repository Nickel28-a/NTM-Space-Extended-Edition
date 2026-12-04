package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import net.minecraft.item.ItemStack;

/** CE-style recipe builder that is understood by {@link SpaceAssembly}. */
public class SpaceAssemblyRecipe {

    final String name;
    ItemStack output = ItemStack.EMPTY;
    RecipesCommon.AStack[] inputs = new RecipesCommon.AStack[0];
    int duration = 100;
    int power = 100;

    public SpaceAssemblyRecipe(String name) {
        this.name = name;
    }

    public SpaceAssemblyRecipe setup(int duration, int power) {
        this.duration = duration;
        this.power = power;
        return this;
    }

    public SpaceAssemblyRecipe outputItems(ItemStack... items) {
        if(items != null && items.length > 0) {
            this.output = items[0];
        }
        return this;
    }

    public SpaceAssemblyRecipe inputItems(RecipesCommon.AStack... stacks) {
        this.inputs = stacks == null ? new RecipesCommon.AStack[0] : stacks;
        return this;
    }

    public SpaceAssemblyRecipe setPools(String pools) {
        return this;
    }

    /** Extended's assembler has no fluid inputs; the requirement is dropped. */
    public SpaceAssemblyRecipe inputFluids(com.hbm.inventory.fluid.FluidStack... stacks) {
        return this;
    }

    public SpaceAssemblyRecipe outputFluids(com.hbm.inventory.fluid.FluidStack... stacks) {
        return this;
    }

    public SpaceAssemblyRecipe setGroup(String group, SpaceAssembly recipes) {
        return this;
    }

    public String getName() {
        return name;
    }
}
