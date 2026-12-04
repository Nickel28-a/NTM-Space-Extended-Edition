package com.hbmspace.inventory.recipes.tweakers;


import com.hbmspace.lib.CircuitCompat;
import com.hbmspace.lib.HbmCompat;
import com.hbmspace.lib.PartCompat;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.inventory.OreDictManager;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemWatzPellet;
import com.hbm.main.CraftingManager;
import com.hbmspace.blocks.ModBlocksSpace;
import com.hbmspace.enums.EnumAddonWatzTypes;
import com.hbmspace.items.ModItemsSpace;
import com.hbmspace.items.enums.ItemEnumsSpace;
import com.hbmspace.util.RecipeUtil;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import static com.hbm.inventory.OreDictManager.*;
import static com.hbmspace.inventory.OreDictManagerSpace.*;

public class CraftingManagerTweaker extends CraftingManager {

    public static void tweak() {
        SmeltingRecipesTweaker.init();

        /* ArmorRecipes */

        // Life support
        CraftingManager.addRecipeAuto(new ItemStack(ModItemsSpace.oxy_plss, 1), "AA", "TC", "RR", 'A', AL.plate(), 'T', ModItems.tank_steel, 'C', CircuitCompat.stack("BASIC"), 'R', RUBBER.ingot());

        // I AM A MAN THAT'S MADE OF MEAT
        // YOU'RE ON THE INTERNET LOOKING AT

        //Feet
        CraftingManager.addRecipeAuto(new ItemStack(ModItemsSpace.flippers, 1), "R R", "R R", 'R', RUBBER.ingot());
        CraftingManager.addRecipeAuto(new ItemStack(ModItemsSpace.heavy_boots, 1), "L L", "S S", 'L', Items.LEATHER, 'S', STEEL.ingot());

        /* ConsumableRecipes */

        CraftingManager.addShapelessAuto(new ItemStack(ModItemsSpace.flesh_burger), Items.BREAD, ModItemsSpace.grilled_flesh);
        RecipeUtil.replaceRecipeAuto(new ItemStack(ModItems.cladding_rubber, 1), hack, "RCR", "CDC", "RCR", 'R', ANY_RUBBER.ingot(), 'C', ANY_COAL_COKE.dust(), 'D', ModItems.ducttape);

        /* ToolRecipes + i don't remember, gah */

        CraftingManager.addRecipeAuto(new ItemStack(ModItemsSpace.transporter_linker, 1), "S", "C", "P", 'S', CircuitCompat.stack("CRT_TUBE"), 'C', CircuitCompat.stack("BASIC"), 'P', AL.plate());
        CraftingManager.addRecipeAuto(new ItemStack(ModItemsSpace.atmosphere_scanner, 1), "QCQ", "WBW", "SSS", 'Q', ModBlocks.glass_quartz, 'C', CircuitCompat.stack("BASIC"), 'W', HbmCompat.wireFine(GOLD), 'B', CircuitCompat.stack("CONTROLLER_CHASSIS"), 'S', STAINLESS.plate());
        Block fissureBomb = HbmCompat.modBlock("fissure_bomb");
        Block semtex = HbmCompat.modBlock("semtex", "block_semtex");
        if (fissureBomb != null && semtex != null) {
            CraftingManager.addRecipeAuto(new ItemStack(fissureBomb, 1), "SUS", "RPR", "SUS", 'S', semtex, 'U', U238.block(), 'R', OreDictManager.getReflector(), 'P', PU239.billet());
        }

        /* MineralRecipes */

        add1To9PairCompat(ModItemsSpace.powder_gallium, ModItemsSpace.powder_gallium_tiny);
        add1To9PairCompat(ModItemsSpace.ingot_nickel, ModItemsSpace.nugget_nickel);
        add1To9PairCompat(ModItemsSpace.ingot_hafnium, ModItemsSpace.nugget_hafnium);
        RecipeUtil.removeAllByOutput(new ItemStack(ModBlocks.block_lanthanium), CraftingManager.hack);
        add1To9PairCompat(ModBlocksSpace.block_osmiridium, ModItems.ingot_osmiridium);
        add1To9PairCompat(ModBlocksSpace.bf_log, ModItemsSpace.woodemium_briquette);
        addMineralSetCompat(ModItemsSpace.nugget_lanthanium, ModItems.ingot_lanthanium, ModBlocks.block_lanthanium);

        add1To9PairCompat(ModItemsSpace.ingot_bk247, ModItemsSpace.nugget_bk247);// TODO: ACTINIDE NUGGETS
        add1To9PairCompat(ModItemsSpace.ingot_cm242, ModItemsSpace.nugget_cm242);
        add1To9PairCompat(ModItemsSpace.ingot_cm243, ModItemsSpace.nugget_cm243);
        add1To9PairCompat(ModItemsSpace.ingot_cm244, ModItemsSpace.nugget_cm244);
        add1To9PairCompat(ModItemsSpace.ingot_cm245, ModItemsSpace.nugget_cm245);
        add1To9PairCompat(ModItemsSpace.ingot_cm246, ModItemsSpace.nugget_cm246);
        add1To9PairCompat(ModItemsSpace.ingot_cm247, ModItemsSpace.nugget_cm247);
        add1To9PairCompat(ModItemsSpace.ingot_cf251, ModItemsSpace.nugget_cf251);
        add1To9PairCompat(ModItemsSpace.ingot_cf252, ModItemsSpace.nugget_cf252);
        add1To9PairCompat(ModItemsSpace.ingot_es253, ModItemsSpace.nugget_es253);

        add1To9PairCompat(ModItemsSpace.ingot_gaas, ModItemsSpace.nugget_gaas);
        add1To9PairCompat(ModItemsSpace.ingot_zinc, ModItemsSpace.nugget_zinc);
        add1To9PairCompat(ModItemsSpace.ingot_gallium, ModItemsSpace.nugget_gallium);
        add1To9PairCompat(ModItemsSpace.ingot_cm_fuel, ModItemsSpace.nugget_cm_fuel);
        add1To9PairCompat(ModItemsSpace.ingot_cm_mix, ModItemsSpace.nugget_cm_mix);
        add1To9PairCompat(ModItemsSpace.ingot_menthol, ModItemsSpace.nugget_menthol);

        addBilletCompat(ModItemsSpace.billet_gaas, ModItemsSpace.ingot_gaas, ModItemsSpace.nugget_gaas);
        addBilletCompat(ModItemsSpace.billet_bk247, ModItemsSpace.ingot_bk247, ModItemsSpace.nugget_bk247, HbmCompat.allNuggets(BK247));
        addBilletCompat(ModItemsSpace.billet_cf251, ModItemsSpace.ingot_cf251, ModItemsSpace.nugget_cf251, HbmCompat.allNuggets(CF251));
        addBilletCompat(ModItemsSpace.billet_cf252, ModItemsSpace.ingot_cf252, ModItemsSpace.nugget_cf252, HbmCompat.allNuggets(CF252));
        addBilletCompat(ModItemsSpace.billet_es253, ModItemsSpace.ingot_es253, ModItemsSpace.nugget_es253, HbmCompat.allNuggets(ES253));
        addBilletCompat(ModItemsSpace.billet_cm242, ModItemsSpace.ingot_cm242, ModItemsSpace.nugget_cm242, HbmCompat.allNuggets(CM242));
        addBilletCompat(ModItemsSpace.billet_cm243, ModItemsSpace.ingot_cm243, ModItemsSpace.nugget_cm243, HbmCompat.allNuggets(CM243));
        addBilletCompat(ModItemsSpace.billet_cm244, ModItemsSpace.ingot_cm244, ModItemsSpace.nugget_cm244, HbmCompat.allNuggets(CM244));
        addBilletCompat(ModItemsSpace.billet_cm245, ModItemsSpace.ingot_cm245, ModItemsSpace.nugget_cm245, HbmCompat.allNuggets(CM245));
        addBilletCompat(ModItemsSpace.billet_cm246, ModItemsSpace.ingot_cm246, ModItemsSpace.nugget_cm246, HbmCompat.allNuggets(CM246));
        addBilletCompat(ModItemsSpace.billet_cm247, ModItemsSpace.ingot_cm247, ModItemsSpace.nugget_cm247, HbmCompat.allNuggets(CM247));
        addBilletCompat(ModItemsSpace.billet_cm_mix, ModItemsSpace.ingot_cm_mix, ModItemsSpace.nugget_cm_mix);
        addBilletCompat(ModItemsSpace.billet_cm_fuel, ModItemsSpace.ingot_cm_fuel, ModItemsSpace.nugget_cm_fuel);
        addBilletCompat(ModItemsSpace.billet_menthol, ModItemsSpace.ingot_menthol, ModItemsSpace.nugget_menthol);


        addShapelessCompat(new ItemStack(ModItemsSpace.billet_bk247, 1), "nuggetBerkelium247", "nuggetBerkelium247", "nuggetBerkelium247", "nuggetBerkelium247", "nuggetBerkelium247", "nuggetBerkelium247");
        addShapelessAuto(new ItemStack(ModItemsSpace.billet_cm_fuel, 3), ModItems.billet_u238, ModItems.billet_u238, ModItemsSpace.billet_cm_mix);
        addShapelessCompat(new ItemStack(ModItemsSpace.billet_cm_fuel, 1), ModItemsSpace.nugget_cm_mix, ModItemsSpace.nugget_cm_mix, "nuggetUranium238", "nuggetUranium238", "nuggetUranium238", "nuggetUranium238");
        addShapelessCompat(new ItemStack(ModItemsSpace.billet_cm_fuel, 1), ModItemsSpace.nugget_cm_mix, ModItemsSpace.nugget_cm_mix, "tinyU238", "tinyU238", "tinyU238", "tinyU238");
        addShapelessAuto(new ItemStack(ModItemsSpace.billet_cm_mix, 3), ModItemsSpace.billet_cm244, ModItemsSpace.billet_cm245, ModItemsSpace.billet_cm245);
        addShapelessCompat(new ItemStack(ModItemsSpace.billet_cm_mix, 1), "nuggetCm244", "nuggetCm244", "nuggetCm245", "nuggetCm245", "nuggetCm245", "nuggetCm245");
        addShapelessCompat(new ItemStack(ModItemsSpace.billet_cm_mix, 1), "tinyCm244", "tinyCm244", "tinyCm245", "tinyCm245", "tinyCm245", "tinyCm245");

        addBilletToIngotCompat(ModItemsSpace.billet_red_copper, ModItems.ingot_red_copper);

        addShapelessCompat(new ItemStack(ModItemsSpace.pellet_rtg_berkelium), ModItemsSpace.billet_bk247, ModItemsSpace.billet_bk247, ModItemsSpace.billet_bk247, NI.plate());
        addShapelessCompat(new ItemStack(ModItemsSpace.pellet_rtg_cf251), ModItemsSpace.billet_cf251, ModItemsSpace.billet_cf251, ModItemsSpace.billet_cf251, NI.plate());
        addShapelessCompat(new ItemStack(ModItemsSpace.pellet_rtg_cf252), ModItemsSpace.billet_cf252, ModItemsSpace.billet_cf252, ModItemsSpace.billet_cf252, NI.plate());
        addShapelessAuto(new ItemStack(ModItems.billet_am_mix, 3), new ItemStack(ModItemsSpace.pellet_rtg_americium_depleted));
        addRecipeAuto(new ItemStack(Item.getItemFromBlock(ModBlocksSpace.block_nickel), 1), "###", "###", "###", '#', ModItemsSpace.ingot_nickel);
        addRecipeAuto(new ItemStack(ModItemsSpace.ingot_nickel, 9), "#", '#', Item.getItemFromBlock(ModBlocksSpace.block_nickel));

        add1To9PairCompat(ModItemsSpace.ingot_australium_greater, ModItems.nugget_australium_greater);
        add1To9PairCompat(ModItemsSpace.ingot_australium_lesser, ModItems.nugget_australium_lesser);
        /*add9To1(OreDictManager.DictFrame.fromOne(ModItems.ore_byproduct, EnumByproduct.B_ARSENIC), new ItemStack(ModItems.ingot_arsenic));
        add9To1(OreDictManager.DictFrame.fromOne(ModItems.ore_byproduct, EnumByproduct.B_STRONTIUM), new ItemStack(ModItems.powder_strontium));*/

        /* PowderRecipes */

        CraftingManager.addShapelessAuto(new ItemStack(Items.DYE, 8, 15), ModItemsSpace.ammonium_nitrate, CA.dust());
        CraftingManager.addShapelessAuto(new ItemStack(ModItems.powder_desh_ready, 1), ModItems.powder_desh_mix, ModItems.bottle_mercury, ModItems.bottle_mercury, ANY_COKE.dust());

        /* RodRecipes */

        addRBMKRodCompat(BK247, ModItemsSpace.rbmk_fuel_bk247);
        addRBMKRodCompat(ModItemsSpace.billet_cm_fuel, ModItemsSpace.rbmk_fuel_lecm);
        addRBMKRodCompat(CMRG, ModItemsSpace.rbmk_fuel_mecm);
        addRBMKRodCompat(CM245, ModItemsSpace.rbmk_fuel_hecm);
        addPelletCompat(PU241, EnumAddonWatzTypes.PU241);
        addPelletCompat(AMF, EnumAddonWatzTypes.AMF);
        addPelletCompat(AMRG, EnumAddonWatzTypes.AMRG);
        addPelletCompat(CMRG, EnumAddonWatzTypes.CMRG);
        addPelletCompat(CMF, EnumAddonWatzTypes.CMF);
        addPelletCompat(BK247, EnumAddonWatzTypes.BK247);
        addPelletCompat(CF252, EnumAddonWatzTypes.CF252);
        addPelletCompat(CF251, EnumAddonWatzTypes.CF251);
        addPelletCompat(ES253, EnumAddonWatzTypes.ES253);
        CraftingManager.addShapelessAuto(new ItemStack(ModItems.rbmk_fuel_drx, 1), ModItems.rbmk_fuel_balefire, ModItems.particle_digamma);

        /* CraftingManager */

        Block machineAmmoPress = HbmCompat.modBlock("machine_ammo_press");
        if (machineAmmoPress != null) {
            RecipeUtil.replaceRecipeAuto(new ItemStack(machineAmmoPress, 1), hack, "IPI", "C C", "SSS", 'I', IRON.ingot(), 'P', Blocks.PISTON, 'C', CU.ingot(), 'S', KEY_STONE);
        }
        Block machineFurnaceBrickOff = HbmCompat.modBlock("machine_furnace_brick_off");
        if (machineFurnaceBrickOff != null) {
            RecipeUtil.replaceRecipeAuto(new ItemStack(machineFurnaceBrickOff), hack, "III", "I I", "BBB", 'I', Items.BRICK, 'B', KEY_STONE);
        }
        RecipeUtil.replaceRecipeAuto(new ItemStack(ModBlocks.reinforced_stone, 4), hack, "FBF", "BFB", "FBF", 'F', KEY_COBBLESTONE, 'B', KEY_STONE);
        Block lightstone = HbmCompat.modBlock("lightstone");
        if (lightstone != null) {
            RecipeUtil.replaceShapelessAuto(new ItemStack(lightstone, 4), hack, KEY_STONE, KEY_STONE, KEY_STONE, CA.dust());
        }
        RecipeUtil.replaceRecipeAuto(new ItemStack(ModItems.photo_panel), hack, " G ", "IPI", " C ", 'G', KEY_ANYPANE, 'I', ModItems.plate_polymer, 'P', CircuitCompat.stack("SILICON"), 'C', CircuitCompat.stack("PCB"));
        Block radAbsorber = HbmCompat.modBlock("rad_absorber");
        if (radAbsorber != null) {
            RecipeUtil.replaceRecipeAuto(new ItemStack(radAbsorber, 1, 0), hack, "ICI", "CPC", "ICI", 'I', CU.ingot(), 'C', ANY_COAL_COKE.dust(), 'P', PB.dust());
            RecipeUtil.replaceRecipeAuto(new ItemStack(radAbsorber, 1, 1), hack, "ICI", "CPC", "ICI", 'I', TI.ingot(), 'C', ANY_COAL_COKE.dust(), 'P', ModBlocks.absorber);
        }
        Block refueler = HbmCompat.modBlock("refueler");
        if (refueler != null) {
            RecipeUtil.replaceRecipeAuto(new ItemStack(refueler), hack, "SS", "HC", "SS", 'S', STAINLESS.plate(), 'H', PartCompat.stack("PISTON_HYDRAULIC"), 'C', CircuitCompat.stack("BASIC"));
        }
        RecipeUtil.replaceRecipeAuto(new ItemStack(ModBlocks.press_preheater), hack, "CCC", "SLS", "TST", 'C', CU.plate(), 'S', KEY_STONE, 'L', Items.LAVA_BUCKET, 'T', W.ingot());
        RecipeUtil.replaceRecipeAuto(new ItemStack(ModItems.laser_crystal_bale, 1), hack, "QDQ", "SBZ", "QDQ", 'Q', ModBlocks.glass_quartz, 'D', DNT.ingot(), 'B', ModItems.egg_balefire, 'S', ModItems.powder_spark_mix, 'Z', ModItemsSpace.powder_zinc);

        addRecipeAuto(DictFrame.fromOne(ModItemsSpace.circuit, ItemEnumsSpace.EnumCircuitType.CAPACITOR_LANTHANIUM), "I", "N", "W", 'I', ModItems.plate_polymer, 'N', LA.nugget(), 'W', HbmCompat.wireFine(AL));
        addRecipeAuto(DictFrame.fromOne(ModItemsSpace.circuit, ItemEnumsSpace.EnumCircuitType.CAPACITOR_LANTHANIUM), "I", "N", "W", 'I', ModItems.plate_polymer, 'N', LA.nugget(), 'W', HbmCompat.wireFine(CU));
        addRecipeAuto(DictFrame.fromOne(ModItemsSpace.circuit, ItemEnumsSpace.EnumCircuitType.GASCHIP), "I", "S", "W", 'I', ModItems.plate_polymer, 'S', DictFrame.fromOne(ModItemsSpace.circuit, ItemEnumsSpace.EnumCircuitType.GAAS), 'W', HbmCompat.wireFine(CU));
        addRecipeAuto(DictFrame.fromOne(ModItemsSpace.circuit, ItemEnumsSpace.EnumCircuitType.GASCHIP), "I", "S", "W", 'I', ModItems.plate_polymer, 'S', DictFrame.fromOne(ModItemsSpace.circuit, ItemEnumsSpace.EnumCircuitType.GAAS), 'W', HbmCompat.wireFine(GOLD));
        addRecipeAuto(DictFrame.fromOne(ModItemsSpace.circuit, ItemEnumsSpace.EnumCircuitType.HFCHIP), "I", "S", "W", 'I', ModItemsSpace.nugget_hafnium, 'S', DictFrame.fromOne(ModItemsSpace.circuit, ItemEnumsSpace.EnumCircuitType.GASCHIP), 'W', HbmCompat.wireFine(GOLD));
        addRecipeAuto(DictFrame.fromOne(ModItemsSpace.circuit, ItemEnumsSpace.EnumCircuitType.MOLYCHIP), "I", "S", "W", 'I', MINGRADE.dust(), 'S', MINGRADE.billet(), 'W', HbmCompat.wireFine(GOLD));
        addRecipeAuto(new ItemStack(ModItemsSpace.turbine_syngas, 1), "BBB", "BSB", "BBB", 'B', ModItemsSpace.blade_syngas, 'S', STAINLESS.ingot());
        addShapelessAuto(new ItemStack(ModItemsSpace.cmug_empty, 1), Items.CLAY_BALL);
        addRecipeAuto(new ItemStack(ModItemsSpace.glass_empty, 1), "G G", "GGG", " G ", 'G', Blocks.GLASS);
        addShapelessAuto(new ItemStack(ModItemsSpace.teacup_empty, 1), Items.CLAY_BALL, ModItems.powder_calcium);
        addRecipeAuto(new ItemStack(ModItemsSpace.stick_vinyl, 3), "L", "L", 'L', ModBlocksSpace.vinyl_planks);
        addRecipeAuto(new ItemStack(ModItemsSpace.stick_pvc, 3), "L", "L", 'L', ModBlocksSpace.pvc_planks);
        addShapelessAuto(new ItemStack(ModBlocksSpace.vinyl_planks, 4), new ItemStack(ModBlocksSpace.vinyl_log));
        addShapelessAuto(new ItemStack(ModBlocksSpace.pvc_planks, 4), new ItemStack(ModBlocksSpace.pvc_log));
        addRecipeAuto(new ItemStack(Items.PAPER, 3), "LL", 'L', ModBlocksSpace.vinyl_planks);
        //addRecipeAuto(new ItemStack(ModBlocksSpace.det_salt, 1), "PIP", "DCD", "PIP", 'P', ModItems.ingot_cobalt, 'D', ModItemsSpace.billet_gaas, 'C', ModBlocks.det_nuke, 'I', Mats.MAT_TCALLOY.make(ModItems.plate_cast));
        addRecipeAuto(new ItemStack(ModItemsSpace.lox_tank, 1), " S ", "BKB", " S ", 'S', STEEL.plate(), 'B', STEEL.bolt(), 'K', oxygenContainerIngredient());

        addRecipeAuto(new ItemStack(ModItemsSpace.beryllium_mirror), "BBN", "BNB", "NBB", 'B', BE.billet(), 'N', ND.wireDense());
        addRecipeAuto(new ItemStack(ModBlocksSpace.air_vent), "IGI", "ICI", "IDI", 'I', IRON.plate(), 'G', Blocks.IRON_BARS, 'C', ModItems.tank_steel, 'D', Blocks.DISPENSER);
        addRecipeAuto(new ItemStack(ModItemsSpace.powder_wd2004, 1), "PPP", "PCP", "PPP", 'P', ModItemsSpace.powder_wd2004_tiny, 'C', ModItems.powder_dineutronium);
        addShapelessAuto(new ItemStack(ModBlocks.pink_log), new ItemStack(ModItemsSpace.powder_wd2004, 10), KEY_LOG);
        addRecipeAuto(new ItemStack(ModItemsSpace.plate_nickel, 4), "##", "##", '#', NI.ingot());
        addRecipeAuto(new ItemStack(ModItemsSpace.plate_stainless, 4), "##", "##", '#', STAINLESS.ingot());
        //addRecipeAuto(new ItemStack(ModItemsSpace.fence_gate, 1),"II", "II", "II", 'I', ModBlocks.fence_metal );
        //addRecipeAuto(new ItemStack(ModItems.laser_crystal_iron, 1),"QGQ", "CSC", "QGQ", 'Q', ModBlocks.glass_quartz, 'G', GAAS.ingot(), 'C', ModItems.crystal_iron, 'S', ModItems.egg_balefire_shard);

        Block fluidDuct = HbmCompat.modBlock("fluid_duct_neo", "fluid_duct");
        if (!HbmCompat.is528Enabled() && fluidDuct != null) {
            addRecipeAuto(new ItemStack(ModBlocksSpace.rbmk_burner, 1), "IGI", "NCN", "IGI", 'C', ModBlocks.rbmk_blank, 'I', fluidDuct, 'G', ModItems.tank_steel, 'N', ModItemsSpace.plate_nickel);
        }

        Block craneInserter = HbmCompat.modBlock("crane_inserter");
        Block craneExtractor = HbmCompat.modBlock("crane_extractor");
        Block craneGrabber = HbmCompat.modBlock("crane_grabber");
        if (craneInserter != null) addRecipeAuto(new ItemStack(craneInserter, 8), "CCC", "C C", "CBC", 'C', STAINLESS.ingot(), 'B', ModBlocks.conveyor);
        if (craneExtractor != null) addRecipeAuto(new ItemStack(craneExtractor, 8), "CCC", "CPC", "CBC", 'C', STAINLESS.ingot(), 'B', ModBlocks.conveyor, 'P', PartCompat.stack("PISTON_PNEUMATIC"));
        if (craneGrabber != null) addRecipeAuto(new ItemStack(craneGrabber, 8), "C C", "P P", "CBC", 'C', STAINLESS.ingot(), 'B', ModBlocks.conveyor, 'P', PartCompat.stack("PISTON_PNEUMATIC"));
    }

    private static void add1To9PairCompat(Item large, Item small) {
        add1To9PairCompat(new ItemStack(large), small);
    }

    private static void add1To9PairCompat(Block large, Item small) {
        add1To9PairCompat(new ItemStack(large), small);
    }

    private static void add1To9PairCompat(ItemStack large, Item small) {
        CraftingManager.addShapelessAuto(new ItemStack(small, 9), large.copy());
        CraftingManager.addRecipeAuto(large.copy(), "###", "###", "###", '#', small);
    }

    private static void addMineralSetCompat(Item nugget, Item ingot, Block block) {
        add1To9PairCompat(ingot, nugget);
        add1To9PairCompat(block, ingot);
    }

    private static void addBilletCompat(Item billet, Item ingot, Item nugget, String... nuggetOreNames) {
        for (String nuggetOreName : nuggetOreNames) {
            CraftingManager.addRecipeAuto(new ItemStack(billet), "###", "###", '#', nuggetOreName);
        }
        CraftingManager.addRecipeAuto(new ItemStack(billet), "###", "###", '#', nugget);
        CraftingManager.addShapelessAuto(new ItemStack(nugget, 6), billet);
        addBilletToIngotCompat(billet, ingot);
    }

    private static void addBilletToIngotCompat(Item billet, Item ingot) {
        CraftingManager.addShapelessAuto(new ItemStack(ingot, 2), billet, billet, billet);
        CraftingManager.addRecipeAuto(new ItemStack(billet, 3), "##", '#', ingot);
    }

    private static void addShapelessCompat(ItemStack output, Object... inputs) {
        CraftingManager.addShapelessAuto(output, inputs);
    }

    private static void addRBMKRodCompat(OreDictManager.DictFrame billet, Item rod) {
        addRBMKRodCompat(billet.billet(), rod);
    }

    private static void addRBMKRodCompat(Item billet, Item rod) {
        addRBMKRodCompat((Object) billet, rod);
    }

    private static void addRBMKRodCompat(Object billet, Item rod) {
        CraftingManager.addShapelessAuto(new ItemStack(rod), ModItems.rbmk_fuel_empty, billet, billet, billet, billet, billet, billet, billet, billet);
    }

    private static void addPelletCompat(OreDictManager.DictFrame ingot, ItemWatzPellet.EnumWatzType type) {
        if (type == null) {
            return;
        }
        CraftingManager.addRecipeAuto(new ItemStack(ModItems.watz_pellet, 1, type.ordinal()), " I ", "IGI", " I ", 'I', ingot.ingot(), 'G', GRAPHITE.ingot());
    }

    private static Object oxygenContainerIngredient() {
        Item gasCanister = HbmCompat.modItem("gas_canister", "canister_generic");
        return gasCanister != null ? gasCanister : ModItems.tank_steel;
    }
}
