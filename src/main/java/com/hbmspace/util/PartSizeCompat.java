package com.hbmspace.util;

import com.hbm.items.weapon.ItemMissile;

import java.lang.reflect.Field;

/**
 * NTM:CE's {@code ItemMissile.PartSize} was an enum with a {@code radius} field (SIZE_10 = 1.0,
 * SIZE_15 = 1.5, SIZE_20 = 2.0, ...). HBM Extended kept the enum but dropped the field, so every
 * {@code part.bottom.radius} read turned into a NoSuchFieldError (e.g. the rocket contrail while
 * flying, and the multi-thruster preview in the assembly GUI).
 */
public final class PartSizeCompat {

    private static final Field RADIUS = findRadius();

    private PartSizeCompat() {
    }

    public static double radius(ItemMissile.PartSize size) {
        if(size == null) return 0D;

        if(RADIUS != null) {
            try {
                return RADIUS.getDouble(size);
            } catch(Throwable ignored) {
            }
        }

        switch(size.name()) {
            case "SIZE_10": return 1.0D;
            case "SIZE_15": return 1.5D;
            case "SIZE_20": return 2.0D;
            case "SIZE_25": return 2.5D;
            case "SIZE_30": return 3.0D;
            default: return 0D;
        }
    }

    private static Field findRadius() {
        try {
            Field field = ItemMissile.PartSize.class.getField("radius");
            field.setAccessible(true);
            return field;
        } catch(Throwable ignored) {
            return null;
        }
    }
}
