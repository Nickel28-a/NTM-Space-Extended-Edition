package com.hbmspace.items;

import com.hbm.util.I18nUtil;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.List;

public class ItemCustomLoreSpace extends ItemBakedSpace {

    private EnumRarity rarity;

    public ItemCustomLoreSpace(String s, String texturePath){
        super(s, texturePath);
    }

    public ItemCustomLoreSpace(String s){
        super(s);
    }

    @Override
    public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
        String key = getTranslationKey() + ".desc";
        String translated = I18nUtil.resolveKey(key);
        if (!key.equals(translated)) {
            tooltip.addAll(Arrays.asList(translated.split("\\$")));
        }
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return rarity != null ? rarity : super.getRarity(stack);
    }

    public ItemCustomLoreSpace setRarity(EnumRarity rarity) {
        this.rarity = rarity;
        return this;
    }
}
