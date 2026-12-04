package com.hbmspace.compat.recipes;

import java.lang.reflect.Method;

/**
 * Bridge for CE-style SILEX recipes.
 *
 * Extended's {@code SILEXRecipes.addRecipe(Object key, int produced, int consumed,
 * ItemFELCrystal.EnumWavelengths, Object[] outputs)} takes the same data, only the laser strength
 * changed from an int (CE) to the enum.
 */
public final class SpaceSilex {

    public static final Recipes recipes = new Recipes();

    private SpaceSilex() {
    }

    public static final class Recipes {

        public void put(Object key, SpaceSilexRecipe recipe) {
            if(key == null || recipe == null || recipe.outputs.isEmpty()) return;

            try {
                Class<?> clazz = Class.forName("com.hbm.inventory.SILEXRecipes");
                Class<?> wavelengths = Class.forName("com.hbm.items.machine.ItemFELCrystal$EnumWavelengths");

                Object[] constants = wavelengths.getEnumConstants();
                int index = Math.max(0, Math.min(constants.length - 1, recipe.wavelength));
                Object strength = constants[index];

                Method add = clazz.getMethod("addRecipe", Object.class, int.class, int.class, wavelengths, Object[].class);
                add.invoke(null, key, recipe.fluidProduced, recipe.fluidConsumed, strength, recipe.outputs.toArray());
            } catch(Throwable t) {
                com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register SILEX recipe", t);
            }
        }
    }
}
