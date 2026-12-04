package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Bridge for the CE-style centrifuge recipe map.
 *
 * Extended's {@code com.hbm.inventory.CentrifugeRecipes} keeps its map private and JEI iterates it
 * assuming every key is a {@link RecipesCommon.ComparableStack} (it casts without checking, so an
 * ore-dict key makes the whole JEI plugin fail). Ore-dict entries are therefore expanded into one
 * comparable entry per matching stack.
 */
public final class SpaceCentrifuge {

    public static final Recipes recipes = new Recipes();

    private static boolean warned;

    private SpaceCentrifuge() {
    }

    public static final class Recipes {

        @SuppressWarnings("unchecked")
        public void put(RecipesCommon.AStack key, ItemStack[] outputs) {
            if(key == null || outputs == null || outputs.length == 0) return;

            try {
                Map<Object, Object> map = raw();

                if(key instanceof RecipesCommon.ComparableStack comparable) {
                    map.put(comparable, outputs);
                } else if(key instanceof RecipesCommon.OreDictStack oreDict) {
                    for(ItemStack stack : oreDict.toStacks()) {
                        if(stack == null || stack.isEmpty()) continue;
                        map.put(new RecipesCommon.ComparableStack(stack), outputs);
                    }
                }
            } catch(Throwable t) {
                if(!warned) {
                    warned = true;
                    com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register centrifuge recipe", t);
                }
            }
        }

        @SuppressWarnings("unchecked")
        private Map<Object, Object> raw() throws Exception {
            Class<?> clazz = Class.forName("com.hbm.inventory.CentrifugeRecipes");
            Field field = clazz.getDeclaredField("recipes");
            field.setAccessible(true);
            return (Map<Object, Object>) field.get(null);
        }
    }
}
