package com.hbmspace.handler.jei;

import com.hbmspace.blocks.ModBlocksSpace;
import com.hbmspace.inventory.recipes.CryoRecipes;
import mezz.jei.api.IGuiHelper;
import net.minecraft.item.ItemStack;

public class CryoHandler extends JEIUniversalHandlerSpace {

    public CryoHandler(IGuiHelper helper) {
        super(helper, JEIConfigSpace.CRYO, "jei.cryogen", new ItemStack[]{new ItemStack(ModBlocksSpace.machine_cryo_distill)}, CryoRecipes.getCryoRecipes());
    }
}
