package com.hbmspace.inventory.recipes.tweakers;

import com.hbmspace.compat.recipes.SpaceSolidification;
import com.hbm.items.ModItems;
import com.hbmspace.blocks.ModBlocksSpace;
import com.hbmspace.items.ModItemsSpace;
import net.minecraft.item.ItemStack;

import static com.hbm.inventory.fluid.Fluids.BLOOD;
import static com.hbm.inventory.fluid.Fluids.CARBONDIOXIDE;
import static com.hbmspace.inventory.fluid.Fluids.AQUEOUS_NICKEL;
import static com.hbmspace.inventory.fluid.Fluids.VINYL;

public class SolidificationRecipesTweaker {

    public static void init() {
        SpaceSolidification.register(BLOOD, 1290, new ItemStack(ModItemsSpace.flesh_wafer, 5));
        SpaceSolidification.register(CARBONDIOXIDE, 1000, ModBlocksSpace.dry_ice);
        SpaceSolidification.register(AQUEOUS_NICKEL, 500, ModItemsSpace.nickel_salts);
        SpaceSolidification.register(VINYL, 1000, ModItems.ingot_pvc);
    }
}
