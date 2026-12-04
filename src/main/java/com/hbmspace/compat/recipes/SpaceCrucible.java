package com.hbmspace.compat.recipes;

import com.hbm.inventory.material.Mats;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Bridge for CE-style crucible recipes.
 *
 * Extended keeps {@code com.hbm.inventory.CrucibleRecipes.recipes} as a static map of
 * {@code id -> CrucibleRecipe}; the recipe class itself has the same constructor and fluent setters,
 * so entries are built reflectively and parked behind a private id range.
 */
public final class SpaceCrucible {

    private static int nextId = 1000;

    private SpaceCrucible() {
    }

    @SuppressWarnings("unchecked")
    public static void register(SpaceCrucibleRecipe recipe) {
        if(recipe == null || recipe.inputs.length == 0 || recipe.outputs.length == 0) return;

        try {
            Class<?> owner = Class.forName("com.hbm.inventory.CrucibleRecipes");
            Class<?> type = Class.forName("com.hbm.inventory.CrucibleRecipes$CrucibleRecipe");

            int id = nextId++;
            Constructor<?> ctor = type.getConstructor(int.class, String.class, int.class, ItemStack.class);
            Object instance = ctor.newInstance(id, recipe.name, recipe.frequency, recipe.icon);

            type.getMethod("inputs", Mats.MaterialStack[].class).invoke(instance, (Object) recipe.inputs);
            type.getMethod("outputs", Mats.MaterialStack[].class).invoke(instance, (Object) recipe.outputs);

            Field field = owner.getField("recipes");
            ((Map<Object, Object>) field.get(null)).put(id, instance);
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register crucible recipe " + recipe.name, t);
        }
    }
}
