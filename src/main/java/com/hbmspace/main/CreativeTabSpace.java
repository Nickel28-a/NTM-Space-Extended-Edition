package com.hbmspace.main;

import com.hbmspace.items.ModItemsSpace;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

/**
 * Dedicated creative tab for everything this addon registers, so its parts do not get mixed
 * with the base mod's ballistic missile parts (which are incompatible with the space rocket
 * assembly station).
 */
public class CreativeTabSpace extends CreativeTabs {

    public CreativeTabSpace() {
        super("hbmspace");
    }

    @Override
    public ItemStack createIcon() {
        return new ItemStack(ModItemsSpace.rp_capsule_20);
    }
}
