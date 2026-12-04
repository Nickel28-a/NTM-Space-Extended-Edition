package com.hbmspace.inventory.recipes.tweakers;

import com.hbm.inventory.recipes.loader.SerializableRecipe;

/**
 * Legacy dispatch: the CE recipe framework called these by handler name. Extended has no such
 * handlers, so the addon registers its recipes explicitly from {@code SpaceMain}; this only stays as
 * a fallback for handlers that still exist. Machines that Extended removed (PUREX, blast furnace,
 * rotary/pyro oven, electrolyser, magic, RBMK outgasser) have no tweaker at all.
 */
public class RecipeTweakerManager {

    public static void initRecipeTweakers() {
        SerializableRecipe.additionalListeners.add(recipeHandlerName -> {
            switch (recipeHandlerName) {
                case "AnvilRecipes": AnvilRecipeTweaker.init(); break;
                case "ArcWelderRecipes": ArcWelderRecipesTweaker.init(); break;
                case "AssemblyMachineRecipes": AssemblyRecipesTweaker.init(); break;
                case "CentrifugeRecipes": CentrifugeRecipesTweaker.init(); break;
                case "ChemicalPlantRecipes": ChemicalPlantRecipesTweaker.init(); break;
                case "CrackingRecipes": CrackingRecipesTweaker.init(); break;
                case "CrucibleRecipes": CrucibleRecipesTweaker.init(); break;
                case "CrystallizerRecipes": CrystallizerRecipesTweaker.init(); break;
                case "CyclotronRecipes": CyclotronRecipesTweaker.init(); break;
                case "FractionRecipes": FractionRecipesTweaker.init(); break;
                case "HadronRecipes": HadronRecipesTweaker.init(); break;
                case "HydrotreatingRecipes": HydrotreatingRecipesTweaker.init(); break;
                case "LiquefactionRecipes": LiquefactionRecipesTweaker.init(); break;
                case "MixerRecipes": MixerRecipesTweaker.init(); break;
                case "PressRecipes": PressRecipesTweaker.init(); break;
                case "RefineryRecipes": RefineryRecipesTweaker.init(); break;
                case "ReformingRecipes": ReformingRecipesTweaker.init(); break;
                case "SILEXRecipes": SILEXRecipesTweaker.init(); break;
                case "ShredderRecipes": ShredderRecipesTweaker.init(); break;
                case "SolderingRecipes": SolderingRecipesTweaker.init(); break;
                case "SolidificationRecipes": SolidificationRecipesTweaker.init(); break;
            }
        });
    }
}
