package com.hbmspace.compat.recipes;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.util.Tuple;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Bridges for the oil processing chain: hydrotreating, reforming and cracking.
 *
 * CE keyed all three by {@code FluidType} with CE fluid stacks; Extended uses Forge fluids and
 * Forge stacks, so both the keys and the values are converted here.
 */
public final class SpaceFluidChain {

    public static final Hydrotreating hydrotreating = new Hydrotreating();
    public static final Reforming reforming = new Reforming();
    public static final Cracking cracking = new Cracking();

    private SpaceFluidChain() {
    }

    public static final class Hydrotreating {
        public void put(FluidType type, Tuple.Triplet<com.hbm.inventory.fluid.FluidStack,
                com.hbm.inventory.fluid.FluidStack, com.hbm.inventory.fluid.FluidStack> value) {
            putTriplet("com.hbm.inventory.HydrotreatingRecipes", type, value);
        }
    }

    public static final class Reforming {
        public void put(FluidType type, Tuple.Triplet<com.hbm.inventory.fluid.FluidStack,
                com.hbm.inventory.fluid.FluidStack, com.hbm.inventory.fluid.FluidStack> value) {
            putTriplet("com.hbm.inventory.ReformingRecipes", type, value);
        }
    }

    public static final class Cracking {
        public void put(FluidType type, Tuple.Pair<com.hbm.inventory.fluid.FluidStack,
                com.hbm.inventory.fluid.FluidStack> value) {
            if(type == null || value == null) return;

            Fluid in = SpaceFluids.get(type);
            FluidStack first = FluidConvert.toForge(value.getKey());
            FluidStack second = FluidConvert.toForge(value.getValue());
            if(in == null || first == null) return;

            FluidStack[] outputs = second == null ? new FluidStack[]{first} : new FluidStack[]{first, second};

            try {
                Class<?> clazz = Class.forName("com.hbm.inventory.CrackRecipes");
                clazz.getMethod("makeRecipe", Fluid.class, FluidStack[].class).invoke(null, in, outputs);
            } catch(Throwable t) {
                com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register cracking recipe for " + type.getName(), t);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void putTriplet(String className, FluidType type,
                                   Tuple.Triplet<com.hbm.inventory.fluid.FluidStack,
                                           com.hbm.inventory.fluid.FluidStack, com.hbm.inventory.fluid.FluidStack> value) {
        if(type == null || value == null) return;

        Fluid in = SpaceFluids.get(type);
        FluidStack first = FluidConvert.toForge(value.getX());
        FluidStack second = FluidConvert.toForge(value.getY());
        FluidStack third = FluidConvert.toForge(value.getZ());
        if(in == null || first == null) return;

        try {
            Class<?> clazz = Class.forName(className);
            Field field = clazz.getField("recipes");
            Map<Object, Object> map = (Map<Object, Object>) field.get(null);
            map.put(in, new Tuple.Triplet<>(first, second, third));
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register " + className + " recipe for " + type.getName(), t);
        }
    }
}
