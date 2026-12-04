package com.hbm.explosion.vanillant.standard;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.interfaces.IPlayerProcessor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;

public class PlayerProcessorStandard implements IPlayerProcessor {
    @Override
    public void process(ExplosionVNT explosion, World world, double posX, double posY, double posZ, HashMap<EntityPlayer, Vec3d> players) {
    }
}
