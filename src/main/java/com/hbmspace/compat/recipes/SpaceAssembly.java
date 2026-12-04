package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

/**
 * Minimal stand-in for NTM:CE's {@code AssemblyMachineRecipes}/{@code GenericRecipe} pair.
 *
 * Extended replaced the CE recipe framework with plain maps
 * ({@code com.hbm.inventory.AssemblerRecipes.recipes / .time / .recipeList}), while the addon's
 * recipe data is written in the CE builder style. This class accepts that style and writes into the
 * Extended registry, so the recipe data itself does not need to be rewritten.
 *
 * The Extended class is accessed reflectively: the addon is compiled against the CE artifacts, which
 * do not contain {@code com.hbm.inventory.AssemblerRecipes} at all.
 *
 * Pools/groups (CE's "auto-switch plates") have no equivalent in Extended and are ignored.
 */
public class SpaceAssembly {

    public static final SpaceAssembly INSTANCE = new SpaceAssembly();

    private static boolean warned;

    public void register(SpaceAssemblyRecipe recipe) {
        if(recipe == null || recipe.output == null || recipe.output.isEmpty()) return;
        if(recipe.inputs == null || recipe.inputs.length == 0) return;

        try {
            Class<?> clazz = Class.forName("com.hbm.inventory.AssemblerRecipes");

            Object key = new RecipesCommon.ComparableStack(recipe.output.copy());

            Map<Object, Object> recipes = rawMap(clazz, "recipes");
            Map<Object, Object> time = rawMap(clazz, "time");
            List<Object> recipeList = rawList(clazz, "recipeList");

            if(recipes != null) recipes.put(key, recipe.inputs);
            if(time != null) time.put(key, Math.max(1, recipe.duration));
            if(recipeList != null && !recipeList.contains(key)) recipeList.add(key);
        } catch(Throwable t) {
            if(!warned) {
                warned = true;
                com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register assembler recipe " + recipe.name, t);
            }
        }
    }

    /** Extended stores assembler recipes by output, there are no stable names to remove. */
    public void removeRecipeByName(String name) {
        // not supported: base recipe names changed with the framework
    }

    @SuppressWarnings("unchecked")
    private static Map<Object, Object> rawMap(Class<?> clazz, String field) throws Exception {
        Field f = clazz.getField(field);
        return (Map<Object, Object>) f.get(null);
    }

    @SuppressWarnings("unchecked")
    private static List<Object> rawList(Class<?> clazz, String field) throws Exception {
        Field f = clazz.getField(field);
        return (List<Object>) f.get(null);
    }
}
