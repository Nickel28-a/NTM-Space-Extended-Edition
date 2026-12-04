package com.hbmspace.compat;

import com.hbm.inventory.fluid.FluidStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.machine.ItemFluidIcon;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import java.lang.reflect.Method;

public final class HbmFluidIconCompat {

    private HbmFluidIconCompat() {
    }

    public static ItemStack make(FluidStack stack) {
        if (stack == null) {
            return ItemStack.EMPTY;
        }

        return make(stack.type, stack.fill, stack.pressure);
    }

    public static ItemStack make(FluidType type, int amount) {
        return make(type, amount, 0);
    }

    public static ItemStack make(FluidType type, int amount, int pressure) {
        Fluid fluid = forgeFluid(type);
        if (fluid != null) {
            ItemStack stack = invokeItemFluidIcon("getStackWithQuantity", new Class<?>[]{Fluid.class, int.class}, fluid, Math.max(0, amount));
            if (!stack.isEmpty()) {
                return stack;
            }
        }

        ItemStack legacy = invokeItemFluidIcon("make", new Class<?>[]{FluidType.class, int.class, int.class}, type, amount, pressure);
        if (!legacy.isEmpty()) {
            return legacy;
        }

        return invokeItemFluidIcon("make", new Class<?>[]{FluidType.class, int.class}, type, amount);
    }

    public static Fluid forgeFluid(FluidType type) {
        if (type == null || type == Fluids.NONE) {
            return null;
        }

        Fluid fluid = type.getFF();
        if (fluid != null) {
            return fluid;
        }

        String forgeName = type.getFFName();
        if (forgeName != null) {
            fluid = FluidRegistry.getFluid(forgeName);
            if (fluid != null) {
                return fluid;
            }
        }

        return FluidRegistry.getFluid(type.getName());
    }

    private static ItemStack invokeItemFluidIcon(String methodName, Class<?>[] parameterTypes, Object... args) {
        try {
            Method method = ItemFluidIcon.class.getMethod(methodName, parameterTypes);
            Object result = method.invoke(null, args);
            return result instanceof ItemStack ? (ItemStack) result : ItemStack.EMPTY;
        } catch (Throwable ignored) {
            return ItemStack.EMPTY;
        }
    }
}
