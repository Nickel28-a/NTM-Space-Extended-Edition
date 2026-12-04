package com.hbmspace.compat.recipes;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.util.Tuple;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Bridge for the CE-style vacuum refinery table.
 *
 * Extended moved it to {@code com.hbm.inventory.VacuumDistillRecipes.vacuum}, keyed by Forge fluid with
 * four Forge stacks - exactly the CE shape after conversion.
 */
public final class SpaceRefinery {

    public static final Vacuum vacuum = new Vacuum();

    private SpaceRefinery() {
    }

    public static final class Vacuum {

        @SuppressWarnings("unchecked")
        public void put(FluidType type, Tuple.Quartet<com.hbm.inventory.fluid.FluidStack,
                com.hbm.inventory.fluid.FluidStack, com.hbm.inventory.fluid.FluidStack,
                com.hbm.inventory.fluid.FluidStack> value) {
            if(type == null || value == null) return;

            Fluid fluid = SpaceFluids.get(type);
            if(fluid == null) {
                com.hbmspace.main.SpaceMain.logger.warn("[hbmspace] skipping vacuum refinery recipe for {}: no Forge fluid", type.getName());
                return;
            }

            FluidStack w = FluidConvert.toForge(value.getW());
            FluidStack x = FluidConvert.toForge(value.getX());
            FluidStack y = FluidConvert.toForge(value.getY());
            FluidStack z = FluidConvert.toForge(value.getZ());
            if(w == null || x == null || y == null || z == null) return;

            try {
                Class<?> clazz = Class.forName("com.hbm.inventory.VacuumDistillRecipes");
                Field field = clazz.getField("vacuum");
                ((Map<Object, Object>) field.get(null)).put(fluid, new Tuple.Quartet<>(w, x, y, z));
            } catch(Throwable t) {
                com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register vacuum refinery recipe for " + type.getName(), t);
            }
        }
    }
}
