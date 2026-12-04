package com.hbmspace.compat.recipes;

import net.minecraftforge.fluids.FluidStack;

import java.util.Map;

/**
 * Bridge for the CE-style liquefaction recipe map ({@code ComparableStack/oreDictKey -> FluidStack}).
 *
 * Extended's {@code com.hbm.inventory.LiquefactionRecipes.recipes} is a plain {@code HashMap<Object, FluidStack>}
 * keyed by the same objects, so only the fluid needs converting.
 */
public final class SpaceLiquefaction {

    public static final Recipes recipes = new Recipes();

    private SpaceLiquefaction() {
    }

    public static final class Recipes {

        public void put(Object key, com.hbm.inventory.fluid.FluidStack stack) {
            FluidStack converted = FluidConvert.toForge(stack);
            if(converted == null) return;

            try {
                raw().put(key, converted);
            } catch(Throwable t) {
                com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not add liquefaction recipe", t);
            }
        }

        public void remove(Object key, com.hbm.inventory.fluid.FluidStack stack) {
            try {
                raw().remove(key);
            } catch(Throwable ignored) {
            }
        }

        @SuppressWarnings("unchecked")
        private Map<Object, Object> raw() throws Exception {
            Class<?> clazz = Class.forName("com.hbm.inventory.LiquefactionRecipes");
            return (Map<Object, Object>) clazz.getField("recipes").get(null);
        }
    }
}
