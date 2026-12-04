package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Bridge for CE-style shredder recipes ({@code ItemStack -> ItemStack}).
 * Extended keeps a map keyed by {@code ComparableStack}, which is exactly what the CE code uses.
 */
public final class SpaceShredder {

    private SpaceShredder() {
    }

    @SuppressWarnings("unchecked")
    public static void setRecipe(ItemStack input, ItemStack output) {
        if(input == null || input.isEmpty() || output == null || output.isEmpty()) return;

        try {
            Class<?> clazz = Class.forName("com.hbm.inventory.ShredderRecipes");
            Field field = clazz.getField("shredderRecipes");
            ((Map<Object, Object>) field.get(null)).put(new RecipesCommon.ComparableStack(input), output);
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register shredder recipe", t);
        }
    }

    @SuppressWarnings("unchecked")
    public static void removeRecipe(ItemStack input) {
        if(input == null || input.isEmpty()) return;

        try {
            Class<?> clazz = Class.forName("com.hbm.inventory.ShredderRecipes");
            Field field = clazz.getField("shredderRecipes");
            ((Map<Object, Object>) field.get(null)).remove(new RecipesCommon.ComparableStack(input));
        } catch(Throwable ignored) {
        }
    }

    /** The recipe data passes plain {@link Item}s in a few places. */
    public static void setRecipe(Item input, ItemStack output) {
        if(input != null) setRecipe(new ItemStack(input), output);
    }

    public static void removeRecipe(Item input) {
        if(input != null) removeRecipe(new ItemStack(input));
    }

    /** ... and blocks in others. */
    public static void setRecipe(net.minecraft.block.Block input, ItemStack output) {
        if(input != null) setRecipe(new ItemStack(input), output);
    }

    public static void removeRecipe(net.minecraft.block.Block input) {
        if(input != null) removeRecipe(new ItemStack(input));
    }
}
