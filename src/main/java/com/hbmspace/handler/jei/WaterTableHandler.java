package com.hbmspace.handler.jei;

import com.hbmspace.lib.HbmCompat;
import mezz.jei.api.IGuiHelper;
import net.minecraft.item.ItemStack;

public class WaterTableHandler extends JEICelestialHandler {

    public WaterTableHandler(IGuiHelper helper) {
        super(helper, JEIConfigSpace.WATER, "jei.fluid_table", new ItemStack[] {
                HbmCompat.modBlockStack("pump_electric", "machine_well"),
                HbmCompat.modBlockStack("pump_steam", "watz_pump")
        }, CelestialJeiRecipes.getWalterRecipes());
    }

}
