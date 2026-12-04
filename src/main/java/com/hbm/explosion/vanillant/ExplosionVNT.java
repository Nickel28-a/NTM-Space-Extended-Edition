package com.hbm.explosion.vanillant;

import com.hbm.explosion.vanillant.interfaces.IBlockAllocator;
import com.hbm.explosion.vanillant.interfaces.IBlockProcessor;
import com.hbm.explosion.vanillant.interfaces.IEntityProcessor;
import com.hbm.explosion.vanillant.interfaces.IExplosionSFX;
import com.hbm.explosion.vanillant.interfaces.IPlayerProcessor;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

import java.util.HashMap;

public class ExplosionVNT {
    public World world;
    public double posX;
    public double posY;
    public double posZ;
    public float size;
    public Entity exploder;
    public Explosion compat;

    private IBlockAllocator blockAllocator;
    private IEntityProcessor entityProcessor;
    private IBlockProcessor blockProcessor;
    private IPlayerProcessor playerProcessor;
    private IExplosionSFX[] effects = new IExplosionSFX[0];

    public ExplosionVNT(World world, double posX, double posY, double posZ, float size) {
        this(world, posX, posY, posZ, size, null);
    }

    public ExplosionVNT(World world, BlockPos pos, float size) {
        this(world, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, size, null);
    }

    public ExplosionVNT(World world, double posX, double posY, double posZ, float size, Entity exploder) {
        this.world = world;
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
        this.size = size;
        this.exploder = exploder;
        this.compat = new Explosion(world, exploder, posX, posY, posZ, size, false, blockAllocator != null);
    }

    public void explode() {
        boolean damagesTerrain = blockAllocator != null || blockProcessor != null;
        this.compat = world.createExplosion(exploder, posX, posY, posZ, size, damagesTerrain);
        HashMap<?, Vec3d> knockback = entityProcessor == null
                ? new HashMap<>()
                : entityProcessor.process(this, world, posX, posY, posZ, size);

        if(playerProcessor != null) {
            @SuppressWarnings("unchecked")
            HashMap<net.minecraft.entity.player.EntityPlayer, Vec3d> players = (HashMap<net.minecraft.entity.player.EntityPlayer, Vec3d>) knockback;
            playerProcessor.process(this, world, posX, posY, posZ, players);
        }

        for(IExplosionSFX effect : effects) {
            if(effect != null) {
                effect.doEffect(this, world, posX, posY, posZ, size);
            }
        }
    }

    public ExplosionVNT setBlockAllocator(IBlockAllocator blockAllocator) {
        this.blockAllocator = blockAllocator;
        return this;
    }

    public ExplosionVNT setEntityProcessor(IEntityProcessor entityProcessor) {
        this.entityProcessor = entityProcessor;
        return this;
    }

    public ExplosionVNT setBlockProcessor(IBlockProcessor blockProcessor) {
        this.blockProcessor = blockProcessor;
        return this;
    }

    public ExplosionVNT setPlayerProcessor(IPlayerProcessor playerProcessor) {
        this.playerProcessor = playerProcessor;
        return this;
    }

    public ExplosionVNT setSFX(IExplosionSFX... effects) {
        this.effects = effects == null ? new IExplosionSFX[0] : effects;
        return this;
    }

    public ExplosionVNT makeStandard() {
        return this;
    }

    public ExplosionVNT makeAmat() {
        return this;
    }
}
