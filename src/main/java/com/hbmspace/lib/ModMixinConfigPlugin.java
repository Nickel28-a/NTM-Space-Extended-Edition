package com.hbmspace.lib;

import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class ModMixinConfigPlugin implements IMixinConfigPlugin {
    private static final String[] MODERN_NTM_INCOMPATIBLE_MIXINS = {
            ".hbm.MixinArmorFSB",
            ".hbm.MixinArmorFSBClient",
            ".hbm.MixinAuxParticlePacketNTAccessor",
            ".hbm.MixinAuxParticlePacketNTHandler",
            ".hbm.MixinItemRTGPelletAccessor",
            ".hbm.MixinNTMWorldGenerator",
            ".hbm.MixinPermaSyncHandler",
            ".hbm.block.MixinBlockPedestal",
            ".hbm.items.MixinItemBedrockOreBase",
            ".hbm.items.MixinItemBedrockOreBaseClient",
            ".hbm.items.MixinItemBedrockOreNew",
            ".hbm.items.MixinItemBedrockOreNewClient",
            ".hbm.items.MixinItemOreDensityScanner",
            ".hbm.jei.MixinOreSlopperHandler",
            ".hbm.recipes.MixinCokerRecipes",
            ".hbm.recipes.MixinGasCentrifugeRecipes",
            ".hbm.recipes.MixinGasCentrifugeRecipes_PseudoFluidType",
            ".hbm.recipes.MixinSerializableRecipe",
            ".hbm.tileentities.MixinTileEntityCondenser",
            ".hbm.tileentities.MixinTileEntityMachineExcavator",
            ".hbm.tileentities.MixinTileEntityOilDrillBase",
            ".hbm.tileentities.MixinTileEntityMachineFrackingTower",
            ".hbm.tileentities.MixinTileEntityMachineOreSlopper",
            ".hbm.tileentities.MixinTileEntityMachinePumpBase"
    };

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public @Nullable String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!HbmCompat.canLoadClass(targetClassName)) {
            return false;
        }

        if (mixinClassName.endsWith(".hbm.tileentities.MixinTileEntityLoadedBase")) {
            return HbmCompat.isModernNtmExtended();
        }

        if (!HbmCompat.hasOldFlowerSystem() && (
                mixinClassName.endsWith(".hbm.block.MixinBlockNTMFlower")
                        || mixinClassName.endsWith(".hbm.items.MixinBlockMetaMetaBlockItem"))) {
            return false;
        }

        if (HbmCompat.isModernNtmExtended()) {
            for (String suffix : MODERN_NTM_INCOMPATIBLE_MIXINS) {
                if (mixinClassName.endsWith(suffix)) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public @Nullable List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
