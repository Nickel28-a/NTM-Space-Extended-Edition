package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidType;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.lang.reflect.Method;

/**
 * Writes the addon's CE-style mixer recipes into HBM Extended's {@code com.hbm.inventory.MixerRecipes}.
 *
 * Extended keys mixer recipes by their output fluid and keeps one recipe per fluid, while the CE data
 * allowed several alternatives - the first registered recipe wins.
 */
public final class SpaceMixer {

    private static Method addRecipe;
    private static boolean unavailable;

    private SpaceMixer() {
    }

    public static void register(FluidType output, SpaceMixerRecipe... recipes) {
        if(output == null || recipes == null || recipes.length == 0 || unavailable) return;

        Fluid outFluid = SpaceFluids.get(output);
        if(outFluid == null) {
            com.hbmspace.main.SpaceMain.logger.warn("[hbmspace] skipping mixer recipe for {}: no Forge fluid", output.getName());
            return;
        }

        for(SpaceMixerRecipe recipe : recipes) {
            FluidStack result = new FluidStack(outFluid, Math.max(1, recipe.amount));

            FluidStack[] inputs = new FluidStack[2];
            int count = 0;
            if(recipe.fluid1 != null) {
                inputs[count] = FluidConvert.toForge(recipe.fluid1);
                if(inputs[count] == null) break;
                count++;
            }
            if(recipe.fluid2 != null) {
                FluidStack second = FluidConvert.toForge(recipe.fluid2);
                if(second == null) break;
                if(count == 0) inputs[0] = second; else inputs[1] = second;
                count++;
            }

            FluidStack[] trimmed = new FluidStack[count];
            System.arraycopy(inputs, 0, trimmed, 0, count);

            try {
                if(addRecipe == null) addRecipe = findMethod();
                if(addRecipe == null) {
                    unavailable = true;
                    return;
                }
                addRecipe.invoke(null, result, trimmed, recipe.solid, Math.max(1, recipe.duration));
                return;
            } catch(Throwable t) {
                com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register mixer recipe for " + output.getName(), t);
                return;
            }
        }
    }

    private static Method findMethod() {
        try {
            Class<?> clazz = Class.forName("com.hbm.inventory.MixerRecipes");
            return clazz.getMethod("addRecipe", FluidStack.class, FluidStack[].class,
                    RecipesCommon.AStack.class, int.class);
        } catch(Throwable ignored) {
            return null;
        }
    }

    /** Kept for symmetry with the other bridges. */
    public static void initTweaker() {
    }
}
