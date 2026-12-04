package com.hbm.explosion.vanillant.standard;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.IExplosionSFX;
import net.minecraft.world.World;

import java.util.List;

public class ExplosionEffectStandard implements IExplosionSFX {
    @Override
    public void doEffect(ExplosionVNT explosion, World world, double posX, double posY, double posZ, float size) {
    }

    public static void performClient(World world, double posX, double posY, double posZ, float size, List<?> blocks) {
    }
}
