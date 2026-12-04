package com.hbm.explosion.vanillant.interfaces;

import com.hbm.explosion.vanillant.ExplosionVNT;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;

public interface IBlockMutator {
    void mutatePre(ExplosionVNT explosion, IBlockState state, BlockPos pos);

    void mutatePost(ExplosionVNT explosion, BlockPos pos);
}
