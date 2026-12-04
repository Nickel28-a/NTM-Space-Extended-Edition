package com.hbmspace.lib;

import com.hbm.inventory.RecipesCommon;
import com.hbm.items.ModItems;
import net.minecraft.item.ItemStack;

public final class CircuitCompat {

    private CircuitCompat() {
    }

    public static int meta(String name) {
        Integer modern = metaFromEnum("com.hbm.items.machine.ItemCircuit$EnumCircuitType", name);
        if (modern != null) {
            return modern;
        }

        Integer legacy = metaFromEnum("com.hbm.items.ItemEnums$EnumCircuitType", name);
        if (legacy != null) {
            return legacy;
        }

        return fallbackMeta(name);
    }

    public static ItemStack stack(String name) {
        return stack(name, 1);
    }

    public static ItemStack stack(String name, int count) {
        return new ItemStack(ModItems.circuit, count, meta(name));
    }

    public static RecipesCommon.ComparableStack comparable(String name) {
        return comparable(name, 1);
    }

    public static RecipesCommon.ComparableStack comparable(String name, int count) {
        return new RecipesCommon.ComparableStack(ModItems.circuit, count, meta(name));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Integer metaFromEnum(String className, String name) {
        try {
            Class<?> enumClass = Class.forName(className, false, CircuitCompat.class.getClassLoader());
            Object value = Enum.valueOf((Class<? extends Enum>) enumClass.asSubclass(Enum.class), name);
            return ((Enum<?>) value).ordinal();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int fallbackMeta(String name) {
        switch (name) {
            case "VACUUM_TUBE": return 0;
            case "CAPACITOR": return 1;
            case "CAPACITOR_TANTALIUM": return 2;
            case "ATOMIC_CLOCK": return 3;
            case "PCB": return 4;
            case "CRT_TUBE": return 5;
            case "SILICON": return 6;
            case "CHIP": return 7;
            case "CHIP_BISMOID": return 8;
            case "CHIP_QUANTUM": return 9;
            case "ANALOG": return 10;
            case "BASIC": return 11;
            case "CAPACITOR_BOARD": return 12;
            case "ADVANCED": return 13;
            case "BISMOID": return 14;
            case "QUANTUM": return 15;
            case "CONTROLLER_CHASSIS": return 16;
            case "CONTROLLER": return 17;
            case "CONTROLLER_ADVANCED": return 18;
            case "CONTROLLER_QUANTUM": return 19;
            default: return 0;
        }
    }
}
