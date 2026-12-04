package com.hbmspace.inventory.recipes.tweakers;


import com.hbm.inventory.RecipesCommon;
import com.hbmspace.blocks.ModBlocksSpace;
import com.hbmspace.compat.recipes.SpaceCyclotron;
import net.minecraft.item.ItemStack;

public class CyclotronRecipesTweaker {

    public static void init() {
        // CE took (particle, target, output, amat); Extended's cyclotron only knows five particle
        // types, so the target/output pair is registered for all of them.
        SpaceCyclotron.register(new RecipesCommon.ComparableStack(ModBlocksSpace.bf_log), new ItemStack(ModBlocksSpace.eu_log), 0);
    }
}
