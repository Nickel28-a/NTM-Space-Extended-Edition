package com.hbmspace.inventory.recipes.tweakers;

import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;


import com.hbmspace.items.ModItemsSpace;
import com.hbmspace.items.enums.ItemEnumsSpace;

import static com.hbmspace.compat.recipes.SpacePress.makeRecipe;
import static com.hbmspace.inventory.OreDictManagerSpace.*;

public class PressRecipesTweaker {

    public static void init() {
        makeRecipe("PLATE", new RecipesCommon.OreDictStack(NI.ingot()), ModItemsSpace.plate_nickel);
        makeRecipe("PLATE", new RecipesCommon.OreDictStack(STAINLESS.ingot()), ModItemsSpace.plate_stainless);
        makeRecipe("CIRCUIT", new RecipesCommon.OreDictStack(GAAS.billet()), OreDictManager.DictFrame.fromOne(ModItemsSpace.circuit, ItemEnumsSpace.EnumCircuitType.GAAS));
    }
}
