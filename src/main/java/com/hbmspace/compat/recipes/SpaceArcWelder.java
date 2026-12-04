package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Bridge for CE-style arc welder recipes.
 *
 * Extended's {@code ArcWelderRecipe} has the same shape as CE's
 * ({@code output, duration, consumption, [fluid], AStack...}), it simply lives in a different package
 * together with its owning class, so the recipe is built reflectively.
 */
public final class SpaceArcWelder {

    public static final Recipes recipes = new Recipes();

    private SpaceArcWelder() {
    }

    public static final class Recipes {

        @SuppressWarnings("unchecked")
        public void add(SpaceArcWelderRecipe recipe) {
            if(recipe == null || recipe.output == null || recipe.output.isEmpty() || recipe.ingredients.length == 0) return;

            try {
                Class<?> owner = Class.forName("com.hbm.inventory.ArcWelderRecipes");
                Class<?> type = Class.forName("com.hbm.inventory.ArcWelderRecipes$ArcWelderRecipe");

                Object instance;
                if(recipe.fluid != null) {
                    Constructor<?> ctor = type.getConstructor(ItemStack.class, int.class, long.class,
                            net.minecraftforge.fluids.FluidStack.class, RecipesCommon.AStack[].class);
                    instance = ctor.newInstance(recipe.output, recipe.duration, recipe.consumption, recipe.fluid, recipe.ingredients);
                } else {
                    Constructor<?> ctor = type.getConstructor(ItemStack.class, int.class, long.class, RecipesCommon.AStack[].class);
                    instance = ctor.newInstance(recipe.output, recipe.duration, recipe.consumption, recipe.ingredients);
                }

                Field field = owner.getField("recipes");
                ((List<Object>) field.get(null)).add(instance);
            } catch(Throwable t) {
                com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register arc welder recipe", t);
            }
        }
    }
}
