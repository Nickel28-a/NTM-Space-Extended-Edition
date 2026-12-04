package com.hbmspace.mixin.mod.hbm;

import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import com.hbmspace.config.SpaceConfig;
import com.hbm.config.WorldConfig;
import com.hbm.main.MainRegistry;
import com.hbmspace.blocks.BlockEnumsSpace;
import com.hbmspace.blocks.ModBlocksSpace;
import com.hbmspace.lib.HbmCompat;
import com.hbmspace.world.feature.OreCaveSpace;
import com.hbmspace.world.feature.OreLayer3DSpace;
import net.minecraft.block.Block;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MainRegistry.class, remap = false)
public class MixinMainRegistry {
    @Unique
    private boolean spc$hem, spc$baux, spc$mal, spc$sulf, spc$asb;

    @Inject(method = "postInit", at = @At("HEAD"))
    private void addon$disableOriginal(FMLPostInitializationEvent event, CallbackInfo ci) {
        spc$hem = spc$getWorldFlag("enableHematite", false);
        spc$baux = spc$getWorldFlag("enableBauxite", false);
        spc$mal = spc$getWorldFlag("enableMalachite", false);
        spc$sulf = spc$getWorldFlag("enableSulfurCave", false);
        spc$asb = spc$getWorldFlag("enableAsbestosCave", false);

        spc$setWorldFlag("enableHematite", false);
        spc$setWorldFlag("enableBauxite", false);
        spc$setWorldFlag("enableMalachite", false);
        spc$setWorldFlag("enableSulfurCave", false);
        spc$setWorldFlag("enableAsbestosCave", false);
    }

    @Inject(method = "postInit", at = @At("TAIL"))
    private void addon$injectSpaceLayers(FMLPostInitializationEvent event, CallbackInfo ci) {
        spc$setWorldFlag("enableHematite", spc$hem);
        spc$setWorldFlag("enableBauxite", spc$baux);
        spc$setWorldFlag("enableMalachite", spc$mal);
        spc$setWorldFlag("enableSulfurCave", spc$sulf);
        spc$setWorldFlag("enableAsbestosCave", spc$asb);

        boolean hem = spc$getWorldFlag("enableHematite", spc$hem);
        boolean baux = spc$getWorldFlag("enableBauxite", spc$baux);
        boolean mal = spc$getWorldFlag("enableMalachite", spc$mal);
        boolean sulf = spc$getWorldFlag("enableSulfurCave", spc$sulf);
        boolean asb = spc$getWorldFlag("enableAsbestosCave", spc$asb);

        // Global caves + layers
        // Sulfur caves can't be defined globally due to vacuums evaporating fluids
        if(hem) spc$oreLayer("ore_hematite", "HEMATITE").setGlobal(true).setScaleH(0.04D).setScaleV(0.25D).setThreshold(230);
        if(baux) spc$oreLayer("ore_aluminium", "BAUXITE").setGlobal(true).setScaleH(0.03D).setScaleV(0.15D).setThreshold(300);
        if(mal) spc$oreLayer("ore_malachite", "MALACHITE").setGlobal(true).setScaleH(0.1D).setScaleV(0.15D).setThreshold(275);


        // Earth caves + layers
        if(sulf) spc$withOptionalFluid(spc$oreCave("ore_sulfur", "SULFUR").setThreshold(1.5D).setRangeMult(20).setYLevel(30).setMaxRange(20));
        if(asb) spc$oreCave("ore_asbestos", "ASBESTOS").setThreshold(1.75D).setRangeMult(20).setYLevel(25).setMaxRange(20);

        // Moon caves + layers
        if(sulf) spc$oreCave("ore_sulfur", "SULFUR").setDimension(SpaceConfig.moonDimension).setThreshold(1.5D).setRangeMult(20).setYLevel(30).setMaxRange(20);
        new OreLayer3DSpace(ModBlocksSpace.stone_resource, BlockEnumsSpace.EnumStoneType.CONGLOMERATE.ordinal()).setDimension(SpaceConfig.moonDimension).setScaleH(0.04D).setScaleV(0.25D).setThreshold(220);

        // Duna caves + layers
        if(sulf) spc$oreCave("ore_sulfur", "SULFUR").setDimension(SpaceConfig.dunaDimension).setThreshold(1.5D).setRangeMult(20).setYLevel(30).setMaxRange(20);

        // Ike caves + layers
        if(sulf) spc$oreCave("ore_sulfur", "SULFUR").setDimension(SpaceConfig.ikeDimension).setThreshold(1.5D).setRangeMult(20).setYLevel(30).setMaxRange(20);
        new OreLayer3DSpace(ModBlocksSpace.stone_resource, BlockEnumsSpace.EnumStoneType.CONGLOMERATE.ordinal()).setDimension(SpaceConfig.ikeDimension).setScaleH(0.04D).setScaleV(0.25D).setThreshold(220);

        // Eve caves + layers
        if(sulf) spc$withOptionalFluid(spc$oreCave("ore_sulfur", "SULFUR").setDimension(SpaceConfig.eveDimension).setThreshold(1.5D).setRangeMult(20).setYLevel(30).setMaxRange(20));
        new OreCaveSpace(ModBlocks.basalt, 0).setDimension(SpaceConfig.eveDimension).setThreshold(0.15D).setRangeMult(40).setYLevel(54).setMaxRange(24).setBlockOverride(ModBlocksSpace.eve_silt).setIgnoreWater(true).setStalagmites(false);

        // Moho caves + layers
        if(sulf) spc$oreCave("ore_sulfur", "SULFUR").setDimension(SpaceConfig.mohoDimension).setThreshold(1.5D).setRangeMult(20).setYLevel(30).setMaxRange(20);

        // Minmus caves + layers
        if(sulf) spc$oreCave("ore_sulfur", "SULFUR").setDimension(SpaceConfig.minmusDimension).setThreshold(1.5D).setRangeMult(20).setYLevel(30).setMaxRange(20);
        new OreLayer3DSpace(ModBlocksSpace.minmus_regolith, 0).setDimension(SpaceConfig.minmusDimension).setScaleH(0.06D).setScaleV(0.25D).setThreshold(220);
        new OreLayer3DSpace(ModBlocksSpace.minmus_smooth, 0).setDimension(SpaceConfig.minmusDimension).setScaleH(0.05D).setScaleV(0.15D).setThreshold(280);
        new OreLayer3DSpace(ModBlocksSpace.stone_resource, BlockEnumsSpace.EnumStoneType.CONGLOMERATE.ordinal()).setDimension(SpaceConfig.minmusDimension).setScaleH(0.04D).setScaleV(0.25D).setThreshold(220);

        // Laythe caves + layers
        if(sulf) spc$withOptionalFluid(spc$oreCave("ore_sulfur", "SULFUR").setDimension(SpaceConfig.laytheDimension).setThreshold(1.5D).setRangeMult(20).setYLevel(30).setMaxRange(20));
        if(asb) spc$oreCave("ore_asbestos", "ASBESTOS").setDimension(SpaceConfig.laytheDimension).setThreshold(1.75D).setRangeMult(20).setYLevel(25).setMaxRange(20);
        new OreCaveSpace(ModBlocksSpace.tumor).setDimension(SpaceConfig.laytheDimension).setThreshold(0.3D).setRangeMult(20).setYLevel(25).setMaxRange(70);
        new OreCaveSpace(ModBlocksSpace.laythe_silt, 6).setDimension(SpaceConfig.laytheDimension).setThreshold(0.25D).setRangeMult(80).setYLevel(54).setMaxRange(24).setBlockOverride(ModBlocksSpace.laythe_silt).setIgnoreWater(true).setStalagmites(false);
        new OreCaveSpace(ModBlocksSpace.laythe_silt, 3).setDimension(SpaceConfig.laytheDimension).setThreshold(0.2D).setRangeMult(60).setYLevel(58).setMaxRange(14).setBlockOverride(ModBlocksSpace.laythe_silt).setIgnoreWater(true).setStalagmites(false);
    }

    @Unique
    private static boolean spc$getWorldFlag(String fieldName, boolean fallback) {
        try {
            return WorldConfig.class.getField(fieldName).getBoolean(null);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    @Unique
    private static void spc$setWorldFlag(String fieldName, boolean value) {
        try {
            WorldConfig.class.getField(fieldName).setBoolean(null, value);
        } catch (Throwable ignored) {
        }
    }

    @Unique
    private static OreLayer3DSpace spc$oreLayer(String eeBlockName, String legacyStoneType) {
        Block stoneResource = HbmCompat.modBlock("stone_resource");
        if (stoneResource != null) {
            return new OreLayer3DSpace(stoneResource, spc$stoneResourceMeta(legacyStoneType));
        }

        Block eeOre = HbmCompat.modBlock(eeBlockName);
        return new OreLayer3DSpace(eeOre != null ? eeOre : ModBlocksSpace.stone_resource, eeOre != null ? 0 : BlockEnumsSpace.EnumStoneType.CONGLOMERATE.ordinal());
    }

    @Unique
    private static OreCaveSpace spc$oreCave(String eeBlockName, String legacyStoneType) {
        Block stoneResource = HbmCompat.modBlock("stone_resource");
        if (stoneResource != null) {
            return new OreCaveSpace(stoneResource, spc$stoneResourceMeta(legacyStoneType));
        }

        Block eeOre = HbmCompat.modBlock(eeBlockName);
        return new OreCaveSpace(eeOre != null ? eeOre : ModBlocksSpace.stone_resource, eeOre != null ? 0 : BlockEnumsSpace.EnumStoneType.CONGLOMERATE.ordinal());
    }

    @Unique
    private static OreCaveSpace spc$withOptionalFluid(OreCaveSpace cave) {
        Block sulfuricAcid = HbmCompat.modBlock("sulfuric_acid_block");
        return sulfuricAcid != null ? cave.withFluid(sulfuricAcid) : cave;
    }

    @Unique
    private static int spc$stoneResourceMeta(String name) {
        try {
            Object value = Enum.valueOf(BlockEnums.EnumStoneType.class, name);
            return ((Enum<?>) value).ordinal();
        } catch (Throwable ignored) {
            return 0;
        }
    }
}
