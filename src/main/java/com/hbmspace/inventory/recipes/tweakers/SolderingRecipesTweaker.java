package com.hbmspace.inventory.recipes.tweakers;


import com.hbmspace.lib.CircuitCompat;
import com.hbmspace.lib.HbmCompat;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.fluid.FluidStack;
import com.hbm.inventory.fluid.Fluids;
import com.hbmspace.compat.recipes.SpaceSoldering;
import com.hbmspace.compat.recipes.SpaceSolderingRecipe;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbmspace.items.ModItemsSpace;
import com.hbmspace.items.enums.ItemEnumsSpace;
import net.minecraft.item.ItemStack;

import java.util.Arrays;

import static com.hbm.inventory.OreDictManager.*;
import static com.hbmspace.compat.recipes.SpaceSoldering.*;

public class SolderingRecipesTweaker {

    private static void rebuildIngredientCaches() {
        toppings.clear();
        pcb.clear();
        solder.clear();

        for (SpaceSolderingRecipe r : recipes) {
            toppings.addAll(Arrays.asList(r.toppings));
            pcb.addAll(Arrays.asList(r.pcb));
            solder.addAll(Arrays.asList(r.solder));
        }
    }

    public static void init() {
        boolean lbsm = HbmCompat.isLbsmSimpleCraftingEnabled();
        boolean no528 = !HbmCompat.is528Enabled();

        recipes.add(new SpaceSolderingRecipe(new ItemStack(ModItemsSpace.circuit, 1, ItemEnumsSpace.EnumCircuitType.AERO.ordinal()), 300, 1_000,
                new RecipesCommon.AStack[]{
                        CircuitCompat.comparable("CHIP", 3)},
                new RecipesCommon.AStack[]{
                        CircuitCompat.comparable("ADVANCED", 1),
                        new RecipesCommon.OreDictStack(RUBBER.ingot(), 4)},
                new RecipesCommon.AStack[]{
                        new RecipesCommon.OreDictStack(HbmCompat.wireFine(PB), 4)}
        ));

        recipes.add(new SpaceSolderingRecipe(new ItemStack(ModItemsSpace.hard_drive, 1), 200, 250,
                new RecipesCommon.AStack[]{
                        CircuitCompat.comparable("CHIP", 2)},
                new RecipesCommon.AStack[]{
                        CircuitCompat.comparable("PCB", 16)},
                new RecipesCommon.AStack[]{
                        new RecipesCommon.OreDictStack(HbmCompat.wireFine(MINGRADE), 4)}
        ));

        recipes.add(new SpaceSolderingRecipe(CircuitCompat.stack("BISMOID", 1), 400, 10_000,
                new FluidStack(com.hbmspace.inventory.fluid.Fluids.POLYTHYLENE, 1_000),
                new RecipesCommon.AStack[]{
                        CircuitCompat.comparable("CHIP_BISMOID", 4),
                        new RecipesCommon.ComparableStack(ModItemsSpace.circuit, lbsm ? 1 : 4, ItemEnumsSpace.EnumCircuitType.GASCHIP),
                        CircuitCompat.comparable("CAPACITOR", lbsm ? 2 : 8)},
                new RecipesCommon.AStack[]{
                        CircuitCompat.comparable("PCB", 6)},
                new RecipesCommon.AStack[]{
                        new RecipesCommon.OreDictStack(HbmCompat.wireFine(PB), 12)}
        ));

        recipes.add(new SpaceSolderingRecipe(CircuitCompat.stack("ADVANCED", 1), 300, 1_000,
                new FluidStack(com.hbmspace.inventory.fluid.Fluids.POLYTHYLENE, 250),
                new RecipesCommon.AStack[]{
                        new RecipesCommon.ComparableStack(ModItemsSpace.circuit, lbsm ? 1 : 2, ItemEnumsSpace.EnumCircuitType.GASCHIP),
                        CircuitCompat.comparable("CAPACITOR", 2)},
                new RecipesCommon.AStack[]{
                        CircuitCompat.comparable("PCB", 4)},
                new RecipesCommon.AStack[]{
                        new RecipesCommon.OreDictStack(HbmCompat.wireFine(PB), 8)}
        ));

        if (!no528) return;

        final int targetMeta = CircuitCompat.meta("CONTROLLER_ADVANCED");

        for (int i = recipes.size() - 1; i >= 0; i--) {
            SpaceSolderingRecipe r = recipes.get(i);
            if (r != null && r.output != null
                    && r.output.getItem() == ModItems.circuit
                    && r.output.getMetadata() == targetMeta) {
                recipes.remove(i);
            }
        }

        recipes.add(new SpaceSolderingRecipe(
                new ItemStack(ModItems.circuit, 1, targetMeta),
                600, 25_000,
                new FluidStack(Fluids.PERFLUOROMETHYL, 4_000),
                new RecipesCommon.AStack[]{
                        CircuitCompat.comparable("CHIP_BISMOID", lbsm ? 8 : 16),
                        CircuitCompat.comparable("CAPACITOR_TANTALIUM", lbsm ? 16 : 48),
                        new RecipesCommon.ComparableStack(ModItemsSpace.circuit, lbsm ? 8 : 32, ItemEnumsSpace.EnumCircuitType.CAPACITOR_LANTHANIUM)
                },
                new RecipesCommon.AStack[]{
                        CircuitCompat.comparable("CONTROLLER_CHASSIS", 1),
                        new RecipesCommon.ComparableStack(ModItems.upgrade_speed_3)
                },
                new RecipesCommon.AStack[]{
                        new RecipesCommon.OreDictStack(HbmCompat.wireFine(PB), 24)
                }
        ));

        rebuildIngredientCaches();
    }
}
