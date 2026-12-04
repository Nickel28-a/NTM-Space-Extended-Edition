package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import com.hbmspace.inventory.recipes.tweakers.ChemicalPlantRecipesTweaker;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Writes the addon's CE-style chemical plant recipes into HBM Extended's
 * {@code com.hbm.inventory.ChemplantRecipes}.
 *
 * Extended keeps parallel maps keyed by recipe id, and its recipe class is not part of the CE
 * artifacts the addon compiles against, so everything goes through reflection.
 */
public class SpaceChemplant {

    public static final SpaceChemplant INSTANCE = new SpaceChemplant();

    private static final int FIRST_ID = 10_000;
    private static int nextId = FIRST_ID;
    private static boolean methodMissing;

    public void register(SpaceChemplantRecipe recipe) {
        if(recipe == null || methodMissing) return;
        if(recipe.outputItems.length == 0 && recipe.outputFluids.length == 0) return;

        net.minecraftforge.fluids.FluidStack[] fluidIn = convert(recipe, recipe.inputFluids, "input");
        if(fluidIn == null) return;

        net.minecraftforge.fluids.FluidStack[] fluidOut = convert(recipe, recipe.outputFluids, "output");
        if(fluidOut == null) return;

        RecipesCommon.AStack[] itemOut = new RecipesCommon.AStack[recipe.outputItems.length];
        for(int i = 0; i < recipe.outputItems.length; i++) {
            itemOut[i] = new RecipesCommon.ComparableStack(recipe.outputItems[i]);
        }

        try {
            Method make = makeRecipeMethod();
            if(make == null) {
                methodMissing = true;
                return;
            }

            int id = nextId++;
            make.invoke(null, id, recipe.name, recipe.inputItems, fluidIn, itemOut, fluidOut, Math.max(1, recipe.duration));
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register chemplant recipe " + recipe.name, t);
        }
    }

    /** Extended keeps a name per id, so removals work by scanning that map. */
    @SuppressWarnings("unchecked")
    public void removeRecipeByName(String name) {
        try {
            Class<?> clazz = Class.forName("com.hbm.inventory.ChemplantRecipes");
            Object names = clazz.getField("recipeNames").get(null);
            if(!(names instanceof Map<?, ?> map)) return;

            List<Object> toRemove = new ArrayList<>();
            for(Map.Entry<?, ?> entry : ((Map<Object, Object>) map).entrySet()) {
                if(name.equals(entry.getValue())) toRemove.add(entry.getKey());
            }

            Method remove = clazz.getMethod("removeRecipe", int.class);
            for(Object id : toRemove) {
                remove.invoke(null, ((Number) id).intValue());
            }
        } catch(Throwable ignored) {
        }
    }

    private static net.minecraftforge.fluids.FluidStack[] convert(SpaceChemplantRecipe recipe,
                                                                  com.hbm.inventory.fluid.FluidStack[] source,
                                                                  String kind) {
        if(source == null || source.length == 0) return new net.minecraftforge.fluids.FluidStack[0];

        net.minecraftforge.fluids.FluidStack[] result = new net.minecraftforge.fluids.FluidStack[source.length];
        for(int i = 0; i < source.length; i++) {
            result[i] = FluidConvert.toForge(source[i]);
            if(result[i] == null) {
                com.hbmspace.main.SpaceMain.logger.warn("[hbmspace] skipping chemplant recipe {}: no Forge fluid for {} ({} fluid)",
                        recipe.name, source[i] != null && source[i].type != null ? source[i].type.getName() : "?", kind);
                return null;
            }
        }
        return result;
    }

    private static Method makeRecipeMethod() throws Exception {
        Class<?> clazz = Class.forName("com.hbm.inventory.ChemplantRecipes");
        return clazz.getMethod("makeRecipe", int.class, String.class,
                RecipesCommon.AStack[].class, net.minecraftforge.fluids.FluidStack[].class,
                RecipesCommon.AStack[].class, net.minecraftforge.fluids.FluidStack[].class, int.class);
    }

    /** Kept so the tweaker can be referenced from SpaceMain without import churn. */
    public static void initTweaker() {
        ChemicalPlantRecipesTweaker.init();
    }
}
