package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;

import java.lang.reflect.Method;

/**
 * Bridge for CE-style crystallizer recipes.
 * Extended's {@code CrystallizerRecipes.addRecipe(Object input, FluidStack acid, ItemStack output)}.
 */
public final class SpaceCrystallizer {

    private SpaceCrystallizer() {
    }

    public static void registerRecipe(Object input, SpaceCrystallizerRecipe recipe) {
        registerRecipe(input, recipe, null);
    }

    public static void registerRecipe(Object input, SpaceCrystallizerRecipe recipe,
                                      com.hbm.inventory.fluid.FluidStack acid) {
        if(input == null || recipe == null || recipe.output == null || recipe.output.isEmpty()) return;

        // Extended puts the stack straight into its map and JEI dereferences it, so a null acid
        // would make the whole JEI plugin fail. CE recipes without acid get a zero amount instead.
        if(acid == null) acid = new com.hbm.inventory.fluid.FluidStack(com.hbm.inventory.fluid.Fluids.SULFURIC_ACID, 0);
        net.minecraftforge.fluids.FluidStack fluid = FluidConvert.toForge(acid);
        if(fluid == null) return;

        try {
            Class<?> clazz = Class.forName("com.hbm.inventory.CrystallizerRecipes");
            Method add = clazz.getMethod("addRecipe", Object.class, net.minecraftforge.fluids.FluidStack.class,
                    net.minecraft.item.ItemStack.class);
            add.invoke(null, input, fluid, recipe.output);
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register crystallizer recipe", t);
        }
    }
}
