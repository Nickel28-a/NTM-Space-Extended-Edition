package com.hbm.interfaces;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface IClimbable {

    default World world() {
        return ((TileEntity) this).getWorld();
    }

    default BlockPos pos() {
        return ((TileEntity) this).getPos();
    }

    boolean isEntityInClimbAABB(EntityLivingBase entity);

    AxisAlignedBB getClimbAABBForIndexing();

    default void registerClimbable() {
    }

    default void unregisterClimbable() {
    }
}
