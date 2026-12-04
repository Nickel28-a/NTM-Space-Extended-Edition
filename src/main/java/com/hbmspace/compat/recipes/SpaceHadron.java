package com.hbmspace.compat.recipes;

import net.minecraft.item.ItemStack;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Bridge for CE-style hadron recipes: Extended's {@code HadronRecipe} kept the exact same constructor
 * ({@code out1, out2, momentum, in1, in2, analysisOnly}), it just lives in another class.
 */
public final class SpaceHadron {

    private SpaceHadron() {
    }

    @SuppressWarnings("unchecked")
    public static void add(ItemStack out1, ItemStack out2, int momentum, ItemStack in1, ItemStack in2, boolean analysisOnly) {
        try {
            Class<?> owner = Class.forName("com.hbm.inventory.HadronRecipes");
            Class<?> type = Class.forName("com.hbm.inventory.HadronRecipes$HadronRecipe");

            Constructor<?> ctor = type.getConstructor(ItemStack.class, ItemStack.class, int.class,
                    ItemStack.class, ItemStack.class, boolean.class);
            Object instance = ctor.newInstance(out1, out2, momentum, in1, in2, analysisOnly);

            Field field = owner.getDeclaredField("recipes");
            field.setAccessible(true);
            ((List<Object>) field.get(null)).add(instance);
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register hadron recipe", t);
        }
    }
}
