package com.hbm.explosion.vanillant.standard;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.IBlockMutator;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;

public class BlockMutatorBulkie implements IBlockMutator {
    protected Block block;
    protected int meta;

    public BlockMutatorBulkie(String name) {
        this(name, 0);
    }

    public BlockMutatorBulkie(String name, int meta) {
        this.meta = meta;
    }

    public BlockMutatorBulkie(Block block) {
        this(block, 0);
    }

    public BlockMutatorBulkie(Block block, int meta) {
        this.block = block;
        this.meta = meta;
    }

    @Override
    public void mutatePre(ExplosionVNT explosion, IBlockState state, BlockPos pos) {
    }

    @Override
    public void mutatePost(ExplosionVNT explosion, BlockPos pos) {
        if(block != null && explosion.world != null && explosion.world.isBlockLoaded(pos)) {
            explosion.world.setBlockState(pos, block.getStateFromMeta(meta), 3);
        }
    }
}
