package com.hbmspace.compat.recipes;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.util.Tuple;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Bridge for CE-style solidification recipes.
 *
 * Extended has the very same table ({@code Fluid -> (amount, ItemStack)}), only the register helpers
 * are private and take Forge fluids, so the entries are written straight into the map.
 */
public final class SpaceSolidification {

    private SpaceSolidification() {
    }

    @SuppressWarnings("unchecked")
    public static void register(FluidType type, int amount, Object output) {
        if(type == null || output == null) return;

        Fluid fluid = SpaceFluids.get(type);
        if(fluid == null) {
            com.hbmspace.main.SpaceMain.logger.warn("[hbmspace] skipping solidification recipe for {}: no Forge fluid", type.getName());
            return;
        }

        ItemStack stack = toStack(output);
        if(stack.isEmpty()) return;

        try {
            Class<?> clazz = Class.forName("com.hbm.inventory.SolidificationRecipes");
            Field field = clazz.getField("recipes");
            ((Map<Object, Object>) field.get(null)).put(fluid, new Tuple.Pair<>(amount, stack));
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register solidification recipe for " + type.getName(), t);
        }
    }

    private static ItemStack toStack(Object output) {
        if(output instanceof ItemStack stack) return stack;
        if(output instanceof Item item) return new ItemStack(item);
        if(output instanceof Block block) return new ItemStack(block);
        return ItemStack.EMPTY;
    }
}
