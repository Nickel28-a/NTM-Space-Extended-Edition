package com.hbmspace.util;

import com.hbm.blocks.IOreType;
import com.hbm.blocks.OreEnumUtil;
import com.hbm.items.ModItems;
import com.hbm.lib.TriFunction;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;

import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Supplier;

public class OreEnumUtilSpace {

    public OreEnumUtilSpace() {
    }

    public static int base4Rand2Fortune(IBlockState state, int fortune, Random rand) {
        return 4 + rand.nextInt(2) + fortune;
    }
    public static int base4Rand5Fortune(IBlockState state, int fortune, Random rand) {
        return 4 + rand.nextInt(5) + fortune;
    }

    public static int base2Rand3Fortune(IBlockState state, int fortune, Random rand) {
        return 2 + rand.nextInt(3) + fortune;
    }

    public static int base1Rand2Fortune(IBlockState state, int fortune, Random rand) {
        return 1 + rand.nextInt(2) + fortune;
    }

    public static int base1Rand3Fortune(IBlockState state, int fortune, Random rand) {
        return 1 + rand.nextInt(3) + fortune;
    }

    /** {@code rare_earth_chunk} only exists in Extended, so the item is looked up by name. */
    private static ItemStack rareEarthChunk() {
        net.minecraft.item.Item item = com.hbmspace.lib.HbmCompat.modItem("rare_earth_chunk");
        if(item == null) item = ModItems.crystal_rare;
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    public enum SpaceOreEnum implements IOreType {

        REDSTONE(() -> new ItemStack(Items.REDSTONE), OreEnumUtilSpace::base4Rand2Fortune),
        EMERALD(() -> new ItemStack(Items.EMERALD), OreEnumUtil::vanillaFortune),
        LAPIS(() -> new ItemStack(Items.DYE, 1, EnumDyeColor.BLUE.getDyeDamage()), OreEnumUtilSpace::base4Rand5Fortune),
        FIRE((state, rand) -> (rand != null && rand.nextInt(10) == 0)
                ? new ItemStack(ModItems.ingot_phosphorus)
                : new ItemStack(ModItems.powder_fire),
                (state, fortune, rand) -> 1),
        GLOWSTONE(() -> new ItemStack(Items.GLOWSTONE_DUST), (state, fortune, rand) -> 1 + rand.nextInt(3)),

        /* Formerly taken from CE's OreEnumUtil.OreEnum, whose drop lambdas reference items and enums
           that no longer exist in Extended (ModItems.chunk_ore, ItemEnums.EnumChunkType). */
        SULFUR(() -> new ItemStack(ModItems.sulfur), OreEnumUtilSpace::base2Rand3Fortune),
        NITER(() -> new ItemStack(ModItems.niter), OreEnumUtilSpace::base2Rand3Fortune),
        FLUORITE(() -> new ItemStack(ModItems.fluorite), OreEnumUtilSpace::base2Rand3Fortune),
        RARE_EARTHS(OreEnumUtilSpace::rareEarthChunk, OreEnumUtilSpace::base1Rand2Fortune),
        COBALT(() -> new ItemStack(ModItems.powder_cobalt), OreEnumUtilSpace::base1Rand2Fortune),
        CINNABAR(() -> new ItemStack(ModItems.nugget_mercury), OreEnumUtilSpace::base1Rand3Fortune),
        DIAMOND(() -> new ItemStack(Items.DIAMOND), OreEnumUtil::vanillaFortune),

        CLUSTER_IRON(() -> new ItemStack(net.minecraft.init.Blocks.IRON_ORE), (state, fortune, rand) -> 1),
        CLUSTER_TITANIUM(() -> new ItemStack(com.hbm.blocks.ModBlocks.ore_titanium), (state, fortune, rand) -> 1),
        CLUSTER_ALUMINIUM(() -> new ItemStack(com.hbm.blocks.ModBlocks.ore_aluminium), (state, fortune, rand) -> 1),
        CLUSTER_COPPER(() -> new ItemStack(com.hbm.blocks.ModBlocks.ore_copper), (state, fortune, rand) -> 1)
        ;

        public final BiFunction<IBlockState, Random, ItemStack> dropFunction;
        public final TriFunction<IBlockState, Integer, Random, Integer> quantityFunction;

        SpaceOreEnum(BiFunction<IBlockState, Random, ItemStack> dropFunction, TriFunction<IBlockState, Integer, Random, Integer> quantityFunction) {
            this.dropFunction = dropFunction;
            this.quantityFunction = quantityFunction;
        }

        SpaceOreEnum(Supplier<ItemStack> drop, TriFunction<IBlockState, Integer, Random, Integer> quantity) {
            this((state, rand) -> new ItemStack(drop.get().getItem(), 1, drop.get().getMetadata()), quantity);
        }

        @Override
        public BiFunction<IBlockState, Random, ItemStack> getDropFunction() { return this.dropFunction; }

        @Override
        public TriFunction<IBlockState, Integer, Random, Integer> getQuantityFunction() { return this.quantityFunction; }
    }
}
