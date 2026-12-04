package com.hbmspace.compat.recipes;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import java.util.Locale;

/**
 * NTM:CE fluid stacks are {@code FluidType}-based, HBM Extended machines work with Forge
 * {@code FluidStack}s. This maps one to the other by registry name.
 */
public final class FluidConvert {

    private FluidConvert() {
    }

    public static net.minecraftforge.fluids.FluidStack toForge(com.hbm.inventory.fluid.FluidStack stack) {
        if(stack == null || stack.type == null || stack.fill <= 0) return null;

        Fluid fluid = find(stack.type.getName());
        if(fluid == null) fluid = SpaceFluids.get(stack.type);
        return fluid == null ? null : new net.minecraftforge.fluids.FluidStack(fluid, stack.fill);
    }

    public static Fluid find(String typeName) {
        if(typeName == null) return null;

        String name = typeName.toLowerCase(Locale.ROOT);
        Fluid fluid = FluidRegistry.getFluid(name);
        if(fluid != null) return fluid;

        fluid = FluidRegistry.getFluid(name.replace(' ', '_'));
        if(fluid != null) return fluid;

        return FluidRegistry.getFluid(name.replace("_", ""));
    }
}
