package com.hbmspace.tileentity.machine;

import com.hbm.blocks.ModBlocks;
import com.hbmspace.blocks.ModBlocksSpace;
import com.hbmspace.lib.HbmCompat;
import net.minecraft.block.Block;

import java.lang.reflect.Field;
import java.util.Collection;

public class TileEntityMachinePumpBaseTweaks {
    @SuppressWarnings("unchecked")
    public static void addSpaceBlocks() {
        try {
            Class<?> pumpBase = Class.forName("com.hbm.tileentity.machine.TileEntityMachinePumpBase");
            Field validBlocksField = pumpBase.getField("validBlocks");
            Object validBlocks = validBlocksField.get(null);
            if (!(validBlocks instanceof Collection)) {
                return;
            }

            Collection<Block> blocks = (Collection<Block>) validBlocks;
            blocks.add(ModBlocksSpace.eve_silt);
            blocks.add(ModBlocksSpace.eve_rock);
            blocks.add(ModBlocksSpace.ike_regolith);
            blocks.add(ModBlocksSpace.ike_stone);
            blocks.add(ModBlocksSpace.duna_sands);
            Block moonTurf = HbmCompat.modBlock("moon_turf");
            if (moonTurf != null) {
                blocks.add(moonTurf);
            }
            blocks.add(ModBlocksSpace.laythe_silt);
            blocks.add(ModBlocksSpace.moho_regolith);
            blocks.add(ModBlocksSpace.minmus_smooth);
            blocks.add(ModBlocksSpace.vinyl_sand);
            blocks.add(ModBlocksSpace.rubber_silt);
            blocks.add(ModBlocksSpace.rubber_grass);
        } catch (ReflectiveOperationException ignored) {
            // NTM Extended 3 no longer exposes the old pump base.
        }
    }
}
