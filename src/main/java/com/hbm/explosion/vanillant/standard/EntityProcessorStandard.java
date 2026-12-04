package com.hbm.explosion.vanillant.standard;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.ICustomDamageHandler;
import com.hbm.explosion.vanillant.interfaces.IEntityProcessor;
import com.hbm.explosion.vanillant.interfaces.IEntityRangeMutator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;

public class EntityProcessorStandard implements IEntityProcessor {
    protected IEntityRangeMutator range;
    protected ICustomDamageHandler damage;
    protected boolean allowSelfDamage;
    protected float rangeMod = 1.0F;

    @Override
    public HashMap<EntityPlayer, Vec3d> process(ExplosionVNT explosion, World world, double posX, double posY, double posZ, float size) {
        HashMap<EntityPlayer, Vec3d> players = new HashMap<>();
        if(damage == null) {
            return players;
        }

        double radius = size * 2.0D * rangeMod;
        AxisAlignedBB box = new AxisAlignedBB(posX - radius, posY - radius, posZ - radius, posX + radius, posY + radius, posZ + radius);
        List<Entity> entities = world.getEntitiesWithinAABBExcludingEntity(allowSelfDamage ? null : explosion.exploder, box);
        for(Entity entity : entities) {
            double distance = entity.getDistance(posX, posY, posZ) / Math.max(1.0D, radius);
            if(distance <= 1.0D) {
                damage.handleAttack(explosion, entity, distance);
            }
        }
        return players;
    }

    public EntityProcessorStandard withRangeMod(float rangeMod) {
        this.rangeMod = rangeMod;
        return this;
    }

    public EntityProcessorStandard withDamageMod(ICustomDamageHandler damage) {
        this.damage = damage;
        return this;
    }

    public EntityProcessorStandard allowSelfDamage() {
        this.allowSelfDamage = true;
        return this;
    }
}
