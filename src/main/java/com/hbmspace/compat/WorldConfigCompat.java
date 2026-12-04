package com.hbmspace.compat;

import com.hbm.config.WorldConfig;

/**
 * Field names in com.hbm.config.WorldConfig differ between NTM:CE (compile target) and
 * NTM:Extended (runtime), e.g. cinnabarSpawn vs cinnebarSpawn. Resolve them reflectively.
 */
public final class WorldConfigCompat {

    private WorldConfigCompat() {
    }

    public static int getInt(String name, int fallback) {
        try {
            return WorldConfig.class.getField(name).getInt(null);
        } catch (Throwable t) {
            return fallback;
        }
    }
}
