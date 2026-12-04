package com.hbm.handler.radiation;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.lang.reflect.Method;

/**
 * Compatibility stub.
 *
 * CE's fluid trait {@code FT_VentRadiation} (bundled in ce-compat, used by the addon's bromide and
 * NMASS fluids) calls {@code ChunkRadiationManager.proxy.incrementRad(world, pos, amount)}. Extended
 * replaced that class with {@code RadiationSystemNT}, so the call is forwarded there.
 */
public class ChunkRadiationManager {

    public static final ProxyClass proxy = new ProxyClass();

    private static Method incrementRad;
    private static boolean resolved;

    public static class ProxyClass {

        public void incrementRad(World world, BlockPos pos, double amount) {
            if(world == null || pos == null || world.isRemote || amount == 0) return;

            try {
                if(!resolved) {
                    resolved = true;
                    Class<?> clazz = Class.forName("com.hbm.handler.RadiationSystemNT");
                    incrementRad = clazz.getMethod("incrementRad", World.class, BlockPos.class, float.class, float.class);
                }
                if(incrementRad != null) {
                    incrementRad.invoke(null, world, pos, (float) amount, 1F);
                }
            } catch(Throwable ignored) {
            }
        }
    }
}
