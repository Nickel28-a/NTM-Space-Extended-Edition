package com.hbmspace.handler.jei;

import com.hbm.blocks.ModBlocks;
import com.hbmspace.blocks.ModBlocksSpace;
import com.hbmspace.compat.HbmFluidIconCompat;
import com.hbmspace.inventory.fluid.Fluids;
import mezz.jei.api.IGuiHelper;
import net.minecraft.item.ItemStack;

import java.util.HashMap;

public class DairyHandler extends JEIUniversalHandlerSpace {

    public DairyHandler(IGuiHelper helper) {
        super(helper, JEIConfigSpace.DAIRY, "jei.dairy", new ItemStack[]{new ItemStack(ModBlocksSpace.machine_milk_reformer)}, getDairyRecipesForJEI());
    }

    public static HashMap<Object, Object> getDairyRecipesForJEI() {

        HashMap<Object, Object> recipes = new HashMap<>();

        ItemStack[] in = new ItemStack[] {
                HbmFluidIconCompat.make(Fluids.MILK, 100),
        };

        ItemStack[] out = new ItemStack[] {
                HbmFluidIconCompat.make(Fluids.EMILK, 50),
                HbmFluidIconCompat.make(Fluids.CMILK, 35),
                HbmFluidIconCompat.make(Fluids.CREAM, 15),
        };

        recipes.put(in, out);

        return recipes;
    }

}
