package com.hbmspace.mixin.mod.hbm.items;


import com.hbmspace.util.EnumCompat;
import com.hbm.items.special.ItemBedrockOreNew;
import com.hbm.util.EnumUtil;
import com.hbmspace.enums.EnumAddonBedrockOreTypes;
import com.hbmspace.lib.HbmCompat;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ItemBedrockOreNew.class)
public abstract class MixinItemBedrockOreNew extends Item {

    /**
     * Replaces the logic behind metadata packing to extend the supported range from 16 constants up to 256 constants.
     */
    @Inject(method = "make(Lcom/hbm/items/special/ItemBedrockOreNew$BedrockOreGrade;Lcom/hbm/items/special/ItemBedrockOreNew$BedrockOreType;I)Lnet/minecraft/item/ItemStack;", at = @At("HEAD"), cancellable = true, remap = false)
    private static void space$make(ItemBedrockOreNew.BedrockOreGrade grade, ItemBedrockOreNew.BedrockOreType type, int amount, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack stack = HbmCompat.modItemStack("bedrock_ore", "ore_bedrock");
        if (!stack.isEmpty()) {
            stack.setCount(amount);
            stack.setItemDamage((grade.ordinal() << 8) | type.ordinal());
            cir.setReturnValue(stack);
        }
    }

    @Inject(method = "getGrade", at = @At("HEAD"), cancellable = true, remap = false)
    private void space$getGrade(int meta, CallbackInfoReturnable<ItemBedrockOreNew.BedrockOreGrade> cir) {
        cir.setReturnValue(EnumCompat.grab(ItemBedrockOreNew.BedrockOreGrade.VALUES, meta >> 8));
    }

    @Inject(method = "getType", at = @At("HEAD"), cancellable = true, remap = false)
    private void space$getType(int meta, CallbackInfoReturnable<ItemBedrockOreNew.BedrockOreType> cir) {
        ItemBedrockOreNew.BedrockOreType[] arr = EnumAddonBedrockOreTypes.ALL_TYPES;
        if (arr == null) arr = ItemBedrockOreNew.BedrockOreType.class.getEnumConstants();
        cir.setReturnValue(EnumCompat.grab(arr, meta & 255));
    }

    @Inject(method = "getSubItems", at = @At("HEAD"), cancellable = true)
    private void space$getSubItems(CreativeTabs tab, NonNullList<ItemStack> items, CallbackInfo ci) {
        if (this.isInCreativeTab(tab)) {
            ItemBedrockOreNew.BedrockOreType[] types = EnumAddonBedrockOreTypes.SPACE_TYPES;
            if (types == null || types.length == 0) types = ItemBedrockOreNew.BedrockOreType.VALUES;
            for (ItemBedrockOreNew.BedrockOreType type : types) {
                for (int i = 0; i < ItemBedrockOreNew.BedrockOreGrade.VALUES.length; i++) {
                    ItemBedrockOreNew.BedrockOreGrade grade = ItemBedrockOreNew.BedrockOreGrade.VALUES[i];
                    // Filters out most states to prevent NEI/JEI spam from huge enum sizes
                    if (tab != CreativeTabs.SEARCH && grade != ItemBedrockOreNew.BedrockOreGrade.BASE) continue;
                    items.add(ItemBedrockOreNew.make(grade, type, 1));
                }
            }
        }
        ci.cancel();
    }
}
