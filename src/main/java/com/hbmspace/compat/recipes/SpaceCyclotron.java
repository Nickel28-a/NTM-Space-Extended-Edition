package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Bridge for CE-style cyclotron recipes.
 *
 * Extended keeps five separate tables (one per particle: lithium, beryllium, carbon, copper,
 * plutonium) and picks the table from the particle item, so a recipe can only exist for those five
 * projectiles. The addon's entry is therefore written into all of them - any of the supported
 * particles produces it.
 */
public final class SpaceCyclotron {

    private static final String[][] TABLES = {
            {"lithium", "liAmat"},
            {"beryllium", "beAmat"},
            {"carbon", "caAmat"},
            {"copper", "coAmat"},
            {"plutonium", "plAmat"}
    };

    private SpaceCyclotron() {
    }

    @SuppressWarnings("unchecked")
    public static void register(RecipesCommon.AStack target, ItemStack output, int amat) {
        if(target == null || output == null || output.isEmpty()) return;

        try {
            Class<?> clazz = Class.forName("com.hbm.inventory.CyclotronRecipes");

            for(String[] pair : TABLES) {
                Field outputField = clazz.getDeclaredField(pair[0]);
                outputField.setAccessible(true);
                ((Map<Object, Object>) outputField.get(null)).put(target, output);

                Field amatField = clazz.getDeclaredField(pair[1]);
                amatField.setAccessible(true);
                ((Map<Object, Object>) amatField.get(null)).put(target, amat);
            }
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register cyclotron recipe", t);
        }
    }
}
