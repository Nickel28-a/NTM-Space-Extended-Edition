package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Method;

/**
 * Bridge for the CE-style press recipes.
 *
 * CE used {@code com.hbm.items.machine.ItemStamp.StampType}, Extended uses
 * {@code com.hbm.inventory.PressRecipes.PressType}; both enums share the constant names, so the
 * conversion is a plain name lookup.
 */
public final class SpacePress {

    private static Method addRecipe;
    private static Class<?> pressType;
    private static boolean unavailable;

    private SpacePress() {
    }

    public static void makeRecipe(String type, RecipesCommon.AStack input, Object output) {
        if(type == null || input == null || output == null || unavailable) return;

        ItemStack result = output instanceof ItemStack stack ? stack
                : output instanceof Item item ? new ItemStack(item) : ItemStack.EMPTY;
        if(result.isEmpty()) return;

        try {
            if(addRecipe == null) {
                Class<?> press = Class.forName("com.hbm.inventory.PressRecipes");
                pressType = Class.forName("com.hbm.inventory.PressRecipes$PressType");
                addRecipe = press.getMethod("addRecipe", pressType, RecipesCommon.AStack.class, ItemStack.class);
            }

            Object constant = findConstant(type);
            if(constant == null) return;

            addRecipe.invoke(null, constant, input, result);
        } catch(Throwable t) {
            unavailable = true;
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register press recipe", t);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object findConstant(String name) {
        try {
            return Enum.valueOf((Class<? extends Enum>) pressType.asSubclass(Enum.class), name);
        } catch(Throwable ignored) {
            return null;
        }
    }
}
