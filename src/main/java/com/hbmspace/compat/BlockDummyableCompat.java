package com.hbmspace.compat;

import com.hbm.blocks.BlockDummyable;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * NTM:CE had BlockDummyable#findCoreTE(IBlockAccess,int,int,int); NTM:Extended 3.x does not.
 * This reimplements it on top of the method both versions do have.
 */
public final class BlockDummyableCompat {

    private BlockDummyableCompat() {
    }

    public static TileEntity findCoreTE(BlockDummyable block, World world, int x, int y, int z) {
        int[] core = block.findCore(world, x, y, z);
        if (core == null) return null;
        return world.getTileEntity(new BlockPos(core[0], core[1], core[2]));
    }
}
