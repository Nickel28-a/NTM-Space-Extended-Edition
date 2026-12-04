package com.hbmspace.compat.recipes;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.util.Tuple;
import net.minecraftforge.fluids.FluidStack;

import java.util.Locale;
import java.util.Map;

/**
 * Bridge for the CE-style fraction map ({@code FluidType -> Pair<FluidStack, FluidStack>}).
 *
 * Extended's {@code com.hbm.inventory.FractionRecipes.fractions} is keyed by fluid name and stores
 * Forge stacks, so both the key and the values are converted here.
 */
public final class SpaceFraction {

    public static final Fractions fractions = new Fractions();

    private SpaceFraction() {
    }

    public static final class Fractions {

        @SuppressWarnings("unchecked")
        public void put(FluidType type, Tuple.Pair<com.hbm.inventory.fluid.FluidStack, com.hbm.inventory.fluid.FluidStack> pair) {
            if(type == null || pair == null) return;

            FluidStack first = FluidConvert.toForge(pair.getKey());
            FluidStack second = FluidConvert.toForge(pair.getValue());
            if(first == null || second == null) return;

            try {
                Class<?> clazz = Class.forName("com.hbm.inventory.FractionRecipes");
                Map<Object, Object> map = (Map<Object, Object>) clazz.getField("fractions").get(null);
                map.put(type.getName().toLowerCase(Locale.ROOT), new Tuple.Pair<>(first, second));
            } catch(Throwable t) {
                com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not add fraction recipe for " + type.getName(), t);
            }
        }
    }
}
