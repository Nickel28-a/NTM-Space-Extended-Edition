package com.hbmspace.mixin.mod.hbm.items;

import com.hbm.blocks.PlantEnums.EnumFlowerPlantType;
import com.hbm.blocks.generic.BlockMeta;
import com.hbmspace.enums.EnumAddonFlowerPlantTypes;
import com.hbmspace.lib.HbmCompat;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockMeta.MetaBlockItem.class)
public abstract class MixinBlockMetaMetaBlockItem extends ItemBlock {

    @Shadow(remap = false)
    private BlockMeta metaBlock;

    private MixinBlockMetaMetaBlockItem(Block block) {
        super(block);
    }

    @Inject(method = "getSubItems", at = @At("HEAD"), cancellable = true)
    private void space$filterPlantFlowerSubItems(@NotNull CreativeTabs tab, @NotNull NonNullList<ItemStack> items, CallbackInfo ci) {
        Block plantFlower = HbmCompat.modBlock("plant_flower");
        if (plantFlower == null || this.metaBlock != plantFlower) {
            return;
        }

        if (this.isInCreativeTab(tab)) {
            addAddonPlantSubItem(items, EnumAddonFlowerPlantTypes.STRAWBERRY);
            addAddonPlantSubItem(items, EnumAddonFlowerPlantTypes.MINT);
        }

        ci.cancel();
    }

    private void addAddonPlantSubItem(NonNullList<ItemStack> items, EnumFlowerPlantType type) {
        if (type != null) {
            items.add(new ItemStack((Item) (Object) this, 1, type.ordinal()));
        }
    }
}
