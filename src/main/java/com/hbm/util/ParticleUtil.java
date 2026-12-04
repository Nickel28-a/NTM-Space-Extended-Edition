package com.hbm.util;

import com.hbmspace.util.ParticleUtilSpace;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class ParticleUtil {

    public static void spawnGasFlame(World world, double x, double y, double z, double mX, double mY, double mZ) {
        if (world == null) {
            return;
        }

        try {
            ParticleUtilSpace.spawnFlare(world, x, y, z, mX, mY, mZ, 1.0F);
        } catch (Throwable ignored) {
            world.spawnParticle(EnumParticleTypes.FLAME, x, y, z, mX, mY, mZ);
        }
    }

    public static void spawnNFlame(World world, double x, double y, double z, double mX, double mY, double mZ) {
        spawnGasFlame(world, x, y, z, mX, mY, mZ);
    }

    public static void spawnDroneLine(World world, double x, double y, double z, double mX, double mY, double mZ, int color) {
        if (world != null) {
            world.spawnParticle(EnumParticleTypes.REDSTONE, x, y, z, mX, mY, mZ);
        }
    }
}
