package com.hbmspace.compat.recipes;

import com.hbm.inventory.material.Mats;
import net.minecraft.item.ItemStack;

/** CE-style crucible recipe builder, consumed by {@link SpaceCrucible}. */
public class SpaceCrucibleRecipe {

    final String name;
    int frequency = 1;
    ItemStack icon = ItemStack.EMPTY;
    Mats.MaterialStack[] inputs = new Mats.MaterialStack[0];
    Mats.MaterialStack[] outputs = new Mats.MaterialStack[0];

    public SpaceCrucibleRecipe(String name) {
        this.name = name;
    }

    public SpaceCrucibleRecipe setup(int frequency, ItemStack icon) {
        this.frequency = frequency;
        this.icon = icon;
        return this;
    }

    public SpaceCrucibleRecipe inputs(Mats.MaterialStack... inputs) {
        this.inputs = inputs;
        return this;
    }

    public SpaceCrucibleRecipe outputs(Mats.MaterialStack... outputs) {
        this.outputs = outputs;
        return this;
    }
}
