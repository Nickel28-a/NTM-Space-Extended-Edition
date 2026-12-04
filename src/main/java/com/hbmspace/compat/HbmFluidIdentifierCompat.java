package com.hbmspace.compat;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.items.machine.IItemFluidIdentifier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import java.lang.reflect.Method;

public final class HbmFluidIdentifierCompat {

    private static Class<?> forgeIdentifierClass;
    private static Method forgeGetType;
    private static boolean searchedForgeIdentifier;

    private HbmFluidIdentifierCompat() {
    }

    public static boolean isIdentifier(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }

        Item item = stack.getItem();
        return item instanceof IItemFluidIdentifier || getForgeIdentifierClass().isInstance(item);
    }

    public static FluidType getType(World world, int x, int y, int z, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return Fluids.NONE;
        }

        Item item = stack.getItem();
        if (item instanceof IItemFluidIdentifier) {
            return ((IItemFluidIdentifier) item).getType(world, x, y, z, stack);
        }

        Fluid fluid = getForgeFluid(stack);
        return fluid == null ? Fluids.NONE : fromForgeFluid(fluid);
    }

    public static FluidType fromForgeFluid(Fluid fluid) {
        if (fluid == null) {
            return Fluids.NONE;
        }

        String forgeName = fluid.getName();
        FluidType direct = Fluids.fromNameCompat(forgeName);
        if (direct != null && direct != Fluids.NONE) {
            return direct;
        }

        for (FluidType type : Fluids.getAll()) {
            if (type == null || type == Fluids.NONE) {
                continue;
            }

            Fluid typeFluid = HbmFluidIconCompat.forgeFluid(type);
            if (fluid == typeFluid || forgeName.equals(type.getName()) || forgeName.equals(type.getFFName())) {
                return type;
            }
        }

        return Fluids.NONE;
    }

    private static Fluid getForgeFluid(ItemStack stack) {
        try {
            Method method = getForgeGetType();
            Object result = method == null ? null : method.invoke(null, stack);
            return result instanceof Fluid ? (Fluid) result : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Class<?> getForgeIdentifierClass() {
        if (!searchedForgeIdentifier) {
            searchedForgeIdentifier = true;
            try {
                forgeIdentifierClass = Class.forName("com.hbm.items.machine.ItemForgeFluidIdentifier");
            } catch (Throwable ignored) {
                forgeIdentifierClass = Void.class;
            }
        }
        return forgeIdentifierClass;
    }

    private static Method getForgeGetType() {
        if (forgeGetType == null) {
            try {
                forgeGetType = getForgeIdentifierClass().getMethod("getType", ItemStack.class);
            } catch (Throwable ignored) {
                return null;
            }
        }
        return forgeGetType;
    }
}
