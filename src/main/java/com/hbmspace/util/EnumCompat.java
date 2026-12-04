package com.hbmspace.util;


/**
 * Extended replaced {@code EnumUtil.grabEnumSafely(Enum[], int)} with a class-based variant, so the
 * addon keeps its own array lookup.
 */
public final class EnumCompat {

    private EnumCompat() {
    }

    @SuppressWarnings("unchecked")
    public static <T extends Enum<?>> T grab(T[] values, int index) {
        if(values == null || values.length == 0) return null;
        if(index < 0 || index >= values.length) return values[0];
        return (T) values[index];
    }
}
