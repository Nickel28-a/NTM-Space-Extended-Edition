package com.hbmspace.lib;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

public final class PartCompat {

    private PartCompat() {
    }

    public static ItemStack stack(String name) {
        ItemStack legacy = HbmCompat.modItemStack("part_generic");
        if (!legacy.isEmpty()) {
            legacy.setItemDamage(meta(name));
            return legacy;
        }

        if ("PISTON_PNEUMATIC".equals(name) || "PISTON_HYDRAULIC".equals(name) || "PISTON_ELECTRIC".equals(name)) {
            return new ItemStack(Blocks.PISTON);
        }

        return ItemStack.EMPTY;
    }

    public static int meta(String name) {
        Integer legacy = metaFromEnum("com.hbm.items.ItemEnums$EnumPartType", name);
        if (legacy != null) {
            return legacy;
        }

        switch (name) {
            case "PISTON_PNEUMATIC": return 0;
            case "PISTON_HYDRAULIC": return 1;
            case "PISTON_ELECTRIC": return 2;
            case "LDE": return 3;
            case "HDE": return 4;
            case "GLASS_POLARIZED": return 5;
            default: return 0;
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Integer metaFromEnum(String className, String name) {
        try {
            Class<?> enumClass = Class.forName(className, false, PartCompat.class.getClassLoader());
            Object value = Enum.valueOf((Class<? extends Enum>) enumClass.asSubclass(Enum.class), name);
            return ((Enum<?>) value).ordinal();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
