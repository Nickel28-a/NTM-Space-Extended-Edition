package com.hbmspace.blocks.fluid;

import com.hbmspace.blocks.ModBlocksSpace;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.block.material.Material;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

public class GenericFluidBlockSpace extends BlockFluidClassic {
    public float damage;
    public DamageSource damageSource;

    public GenericFluidBlockSpace(Fluid fluid, Material material, String s) {
        super(fluid, material);
        setTranslationKey(s);
        setRegistryName(s);
        displacements.put(this, false);
        ModBlocksSpace.ALL_BLOCKS.add(this);
    }

    public GenericFluidBlockSpace setDamage(DamageSource damageSource, float damage) {
        this.damageSource = damageSource;
        this.damage = damage;
        return this;
    }

    @Override
    public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
        if (damageSource == null || world.isRemote) {
            return;
        }

        entity.attackEntityFrom(damageSource, damage);
    }
}
