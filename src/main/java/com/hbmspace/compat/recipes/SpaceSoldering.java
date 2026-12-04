package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Bridge for CE-style soldering recipes.
 *
 * The CE data adds recipes to a list and keeps ingredient caches ({@code toppings}, {@code pcb},
 * {@code solder}); Extended has exactly the same structure with Forge fluids. The recipes are
 * collected here and pushed into Extended by {@link #commit()} after the data was built.
 */
public final class SpaceSoldering {

    public static final List<SpaceSolderingRecipe> recipes = new java.util.ArrayList<>();
    public static final Set<RecipesCommon.AStack> toppings = new HashSet<>();
    public static final Set<RecipesCommon.AStack> pcb = new HashSet<>();
    public static final Set<RecipesCommon.AStack> solder = new HashSet<>();
    public static final Set<net.minecraftforge.fluids.Fluid> fluids = new HashSet<>();

    private SpaceSoldering() {
    }

    @SuppressWarnings("unchecked")
    public static void commit() {
        if(recipes.isEmpty()) return;

        try {
            Class<?> owner = Class.forName("com.hbm.inventory.SolderingRecipes");
            Class<?> type = Class.forName("com.hbm.inventory.SolderingRecipes$SolderingRecipe");

            List<Object> target = (List<Object>) owner.getField("recipes").get(null);
            Set<Object> top = (Set<Object>) owner.getField("toppings").get(null);
            Set<Object> board = (Set<Object>) owner.getField("pcb").get(null);
            Set<Object> paste = (Set<Object>) owner.getField("solder").get(null);
            Set<Object> liquid = (Set<Object>) owner.getField("fluids").get(null);

            Constructor<?> withFluid = type.getConstructor(net.minecraft.item.ItemStack.class, int.class, long.class,
                    net.minecraftforge.fluids.FluidStack.class, RecipesCommon.AStack[].class,
                    RecipesCommon.AStack[].class, RecipesCommon.AStack[].class);
            Constructor<?> withoutFluid = type.getConstructor(net.minecraft.item.ItemStack.class, int.class, long.class,
                    RecipesCommon.AStack[].class, RecipesCommon.AStack[].class, RecipesCommon.AStack[].class);

            for(SpaceSolderingRecipe recipe : recipes) {
                Object instance = recipe.fluid != null
                        ? withFluid.newInstance(recipe.output, recipe.duration, recipe.consumption, recipe.fluid,
                                recipe.toppings, recipe.pcb, recipe.solder)
                        : withoutFluid.newInstance(recipe.output, recipe.duration, recipe.consumption,
                                recipe.toppings, recipe.pcb, recipe.solder);

                target.add(instance);
                if(recipe.fluid != null) liquid.add(recipe.fluid.getFluid());
            }

            top.addAll(toppings);
            board.addAll(pcb);
            paste.addAll(solder);
            fluids.forEach(fluid -> liquid.add(fluid));
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register soldering recipes", t);
        }
    }
}
