package com.hbmspace.util;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.lang.reflect.Method;

/**
 * HBM Extended removed {@code com.hbm.world.feature.BedrockOre}; the addon's celestial worldgen still
 * called it (10% of chunks), which is a NoClassDefFoundError while generating a planet.
 *
 * The call is routed through reflection and skipped when the class is absent.
 */
public final class BedrockOreCompat {

    private static final Method EIGHT_ARG = find("generate", 8);
    private static final Method SEVEN_ARG = find("generate", 7);

    private BedrockOreCompat() {
    }

    public static void generate(World world, int x, int z, ItemStack stack, Object drillAcid, int color, int amount, Block stone) {
        if(EIGHT_ARG == null) return;
        try {
            EIGHT_ARG.invoke(null, world, x, z, stack, drillAcid, color, amount, stone);
        } catch(Throwable ignored) {
        }
    }

    public static void generate(World world, int x, int z, ItemStack stack, Object drillAcid, int color, int amount) {
        if(SEVEN_ARG == null) return;
        try {
            SEVEN_ARG.invoke(null, world, x, z, stack, drillAcid, color, amount);
        } catch(Throwable ignored) {
        }
    }

    private static Method find(String name, int params) {
        try {
            Class<?> clazz = Class.forName("com.hbm.world.feature.BedrockOre", false, BedrockOreCompat.class.getClassLoader());
            for(Method method : clazz.getMethods()) {
                if(method.getName().equals(name) && method.getParameterCount() == params) {
                    return method;
                }
            }
        } catch(Throwable ignored) {
        }
        return null;
    }
}
