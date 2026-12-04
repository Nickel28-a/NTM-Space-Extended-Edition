package com.hbmspace.util;

import net.minecraft.world.biome.Biome;

/**
 * NTM:CE had a {@code BiomeGenCraterBase} marker class; HBM Extended dropped all of its biome classes,
 * so an {@code instanceof} against it is a NoClassDefFoundError as soon as a world ticks
 * (crash came from ChunkProviderCelestial#getPossibleCreatures).
 */
public final class BiomeCompat {

    private static final String[] CRATER_CLASSES = {
            "com.hbm.world.biome.BiomeGenCraterBase",
            "com.hbm.world.biome.BiomeGenCrater",
            "com.hbm.world.biome.BiomeCrater"
    };

    private static final Class<?> CRATER = findFirst();

    private BiomeCompat() {
    }

    public static boolean isCrater(Biome biome) {
        return biome != null && CRATER != null && CRATER.isInstance(biome);
    }

    private static Class<?> findFirst() {
        for(String name : CRATER_CLASSES) {
            try {
                return Class.forName(name, false, BiomeCompat.class.getClassLoader());
            } catch(Throwable ignored) {
            }
        }
        return null;
    }
}
