package com.hbm.explosion.vanillant.interfaces;

import com.hbm.explosion.vanillant.ExplosionVNT;
import net.minecraft.world.World;

public interface IExplosionSFX {
    void doEffect(ExplosionVNT explosion, World world, double posX, double posY, double posZ, float size);
}
