package com.hbmspace.inventory.recipes.tweakers;

import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbmspace.compat.recipes.SpaceShredder;
import com.hbm.items.ModItems;
import com.hbmspace.blocks.BlockEnumsSpace;
import com.hbmspace.blocks.ModBlocksSpace;
import com.hbmspace.inventory.OreDictManagerSpace;
import com.hbmspace.items.ModItemsSpace;
import com.hbmspace.items.enums.ItemEnumsSpace;
import com.hbmspace.lib.HbmCompat;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;

public class ShredderRecipesTweaker {

    public static void init() {
        SpaceShredder.removeRecipe(new ItemStack(ModBlocks.ore_nether_fire));
        SpaceShredder.removeRecipe(new ItemStack(Blocks.STONE));
        // TODO
        SpaceShredder.setRecipe(Items.WHEAT, new ItemStack(ModItemsSpace.flour));
        SpaceShredder.setRecipe(ModBlocks.reinforced_light, new ItemStack(Items.GLOWSTONE_DUST, 4));
        SpaceShredder.setRecipe(new ItemStack(ModBlocksSpace.ore_glowstone, 1, OreDictionary.WILDCARD_VALUE), new ItemStack(Items.GLOWSTONE_DUST, 4));

        SpaceShredder.setRecipe(ModBlocksSpace.ore_quartz, new ItemStack(ModItems.powder_quartz, 2));
        SpaceShredder.setRecipe(new ItemStack(ModBlocksSpace.ore_fire, 1, OreDictionary.WILDCARD_VALUE), new ItemStack(ModItems.powder_fire, 6));
        SpaceShredder.setRecipe(ModBlocksSpace.ore_fire, new ItemStack(ModItems.powder_fire, 6));

        SpaceShredder.setRecipe(ModBlocksSpace.ore_gas_empty, new ItemStack(Blocks.GRAVEL, 1));
        SpaceShredder.setRecipe(new ItemStack(ModBlocksSpace.ore_rare, 1, OreDictionary.WILDCARD_VALUE), new ItemStack(ModItems.powder_desh_mix, 1));

        SpaceShredder.setRecipe(ModItemsSpace.crystal_cleaned, new ItemStack(ModItemsSpace.mineral_dust, 4));
        //SpaceShredder.setRecipe(ModBlocksSpace.laythe_coral_block, new ItemStack(ModItems.powder_calcium, 4));

        SpaceShredder.setRecipe(new ItemStack(ModBlocksSpace.ore_mineral, 1, OreDictionary.WILDCARD_VALUE), new ItemStack(ModItemsSpace.mineral_dust, 1)); // it was deserved

        SpaceShredder.setRecipe(ModItemsSpace.bean_roast, new ItemStack(ModItemsSpace.powder_coffee, 1));

        Block ntmStoneResource = HbmCompat.modBlock("stone_resource");
        if (ntmStoneResource != null) {
            SpaceShredder.setRecipe(OreDictManager.DictFrame.fromOne(ntmStoneResource, BlockEnums.EnumStoneType.LIMESTONE), new ItemStack(ModItems.powder_calcium, 4));
        }
        SpaceShredder.setRecipe(OreDictManager.DictFrame.fromOne(ModBlocksSpace.stone_resource, BlockEnumsSpace.EnumStoneType.CALCIUM), new ItemStack(ModItems.powder_calcium, 6));

        SpaceShredder.setRecipe(new ItemStack(ModBlocksSpace.ore_nickel, 1, OreDictionary.WILDCARD_VALUE), OreDictManager.DictFrame.fromOne(ModItemsSpace.chunk_ore, ItemEnumsSpace.EnumChunkType.PENTLANDITE, 2));

        SpaceShredder.setRecipe(new ItemStack(ModBlocksSpace.vinyl_log), new ItemStack(ModItemsSpace.powder_rubber, 4));
        SpaceShredder.setRecipe(new ItemStack(ModBlocksSpace.pvc_log), new ItemStack(ModItemsSpace.powder_pvc, 4));
        SpaceShredder.setRecipe(new ItemStack(ModBlocksSpace.vinyl_planks), new ItemStack(ModItemsSpace.powder_rubber, 1));
        SpaceShredder.setRecipe(new ItemStack(ModBlocksSpace.pvc_planks), new ItemStack(ModItemsSpace.powder_pvc, 1));

        List<ItemStack> stones = OreDictionary.getOres(OreDictManagerSpace.KEY_STONE);
        List<ItemStack> cobbles = OreDictionary.getOres(OreDictManager.KEY_COBBLESTONE);
        List<ItemStack> sands = OreDictionary.getOres(OreDictManager.KEY_SAND);

        for (ItemStack stone : stones) SpaceShredder.setRecipe(stone, new ItemStack(Blocks.GRAVEL, 1));
        for (ItemStack cobble : cobbles) SpaceShredder.setRecipe(cobble, new ItemStack(Blocks.GRAVEL, 1));
        for (ItemStack sand : sands) SpaceShredder.setRecipe(sand, new ItemStack(ModItems.dust, 2));

        SpaceShredder.setRecipe(ModItemsSpace.crystal_nickel, new ItemStack(ModItemsSpace.powder_nickel, 3));
        SpaceShredder.setRecipe(ModItemsSpace.crystal_niobium, new ItemStack(ModItems.powder_niobium, 3));
        SpaceShredder.setRecipe(ModItemsSpace.crystal_zinc, new ItemStack(ModItemsSpace.powder_zinc, 3));
    }
}
