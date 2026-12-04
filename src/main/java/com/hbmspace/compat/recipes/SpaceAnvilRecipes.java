package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Bridge for CE-style anvil construction recipes.
 *
 * Extended's {@code AnvilRecipes} keeps {@code constructionRecipes} private and its recipe classes
 * live in another package, so recipes are collected here and pushed in reflectively by {@link #commit()}.
 */
public final class SpaceAnvilRecipes {

    public static final List<AnvilConstructionRecipe> constructionRecipes = new ArrayList<>();

    private SpaceAnvilRecipes() {
    }

    public enum OverlayType {
        NONE, CONSTRUCTION, RECYCLING, SMITHING
    }

    public static class AnvilOutput {
        public final ItemStack stack;
        public final float chance;

        public AnvilOutput(ItemStack stack) {
            this(stack, 1F);
        }

        public AnvilOutput(ItemStack stack, float chance) {
            this.stack = stack;
            this.chance = chance;
        }
    }

    public static class AnvilConstructionRecipe {
        final RecipesCommon.AStack[] input;
        final AnvilOutput[] output;
        int tierLower = 0;
        int tierUpper = 0;
        OverlayType overlay = OverlayType.NONE;

        public AnvilConstructionRecipe(RecipesCommon.AStack input, AnvilOutput output) {
            this(new RecipesCommon.AStack[]{input}, new AnvilOutput[]{output});
        }

        public AnvilConstructionRecipe(RecipesCommon.AStack[] input, AnvilOutput output) {
            this(input, new AnvilOutput[]{output});
        }

        public AnvilConstructionRecipe(RecipesCommon.AStack input, AnvilOutput[] output) {
            this(new RecipesCommon.AStack[]{input}, output);
        }

        public AnvilConstructionRecipe(RecipesCommon.AStack[] input, AnvilOutput[] output) {
            this.input = input;
            this.output = output;
        }

        public AnvilConstructionRecipe setTier(int tier) {
            this.tierLower = tier;
            this.tierUpper = tier;
            return this;
        }

        public AnvilConstructionRecipe setTierRange(int lower, int upper) {
            this.tierLower = lower;
            this.tierUpper = upper;
            return this;
        }

        public AnvilConstructionRecipe setOverlay(OverlayType overlay) {
            this.overlay = overlay;
            return this;
        }
    }

    @SuppressWarnings("unchecked")
    public static void commit() {
        if(constructionRecipes.isEmpty()) return;

        try {
            Class<?> owner = Class.forName("com.hbm.inventory.AnvilRecipes");
            Class<?> recipeType = Class.forName("com.hbm.inventory.AnvilRecipes$AnvilConstructionRecipe");
            Class<?> outputType = Class.forName("com.hbm.inventory.AnvilRecipes$AnvilOutput");
            Class<?> overlayType = Class.forName("com.hbm.inventory.AnvilRecipes$OverlayType");

            Constructor<?> outputCtor = outputType.getConstructor(ItemStack.class);
            Constructor<?> recipeCtor = recipeType.getConstructor(RecipesCommon.AStack[].class, outputType);
            Constructor<?> recipeMultiCtor = recipeType.getConstructor(RecipesCommon.AStack[].class, outputType.arrayType());
            java.lang.reflect.Method setTier = recipeType.getMethod("setTier", int.class);
            java.lang.reflect.Method setTierRange = recipeType.getMethod("setTierRange", int.class, int.class);
            java.lang.reflect.Method setOverlay = recipeType.getMethod("setOverlay", overlayType);

            Field field = owner.getDeclaredField("constructionRecipes");
            field.setAccessible(true);
            List<Object> target = (List<Object>) field.get(null);

            for(AnvilConstructionRecipe recipe : constructionRecipes) {
                Object result;
                if(recipe.output.length == 1) {
                    Object out = outputCtor.newInstance(recipe.output[0].stack);
                    result = recipeCtor.newInstance(recipe.input, out);
                } else {
                    Object[] outs = new Object[recipe.output.length];
                    for(int i = 0; i < outs.length; i++) outs[i] = outputCtor.newInstance(recipe.output[i].stack);
                    Object array = java.lang.reflect.Array.newInstance(outputType, outs.length);
                    for(int i = 0; i < outs.length; i++) java.lang.reflect.Array.set(array, i, outs[i]);
                    result = recipeMultiCtor.newInstance(recipe.input, array);
                }

                if(recipe.tierLower != recipe.tierUpper) {
                    setTierRange.invoke(result, recipe.tierLower, recipe.tierUpper);
                } else {
                    setTier.invoke(result, recipe.tierLower);
                }

                if(recipe.overlay != OverlayType.NONE) {
                    Object constant = constant(overlayType, recipe.overlay.name());
                    if(constant != null) setOverlay.invoke(result, constant);
                }

                target.add(result);
            }
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register anvil recipes", t);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object constant(Class<?> enumType, String name) {
        try {
            return Enum.valueOf((Class<? extends Enum>) enumType.asSubclass(Enum.class), name);
        } catch(Throwable ignored) {
            return null;
        }
    }
}
