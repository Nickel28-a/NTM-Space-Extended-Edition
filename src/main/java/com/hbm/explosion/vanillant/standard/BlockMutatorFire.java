package com.hbm.explosion.vanillant.standard;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.IBlockMutator;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;

public class BlockMutatorFire implements IBlockMutator {
    @Override
    public void mutatePre(ExplosionVNT explosion, IBlockState state, BlockPos pos) {
    }

    @Override
    public void mutatePost(ExplosionVNT explosion, BlockPos pos) {
        if(explosion.world != null && explosion.world.isAirBlock(pos) && Blocks.FIRE.canPlaceBlockAt(explosion.world, pos)) {
            explosion.world.setBlockState(pos, Blocks.FIRE.getDefaultState(), 3);
        }
    }
}
