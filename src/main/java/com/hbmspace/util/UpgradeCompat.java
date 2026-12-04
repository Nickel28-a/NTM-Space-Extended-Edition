package com.hbmspace.util;

import net.minecraftforge.items.IItemHandler;

import java.lang.reflect.Method;

/**
 * Extended renamed CE's {@code UpgradeManagerNT} to {@code UpgradeManager} and changed its slot scan
 * from {@code checkSlots(inv, from, to)} to {@code eval(inv, from, to)}; the addon compiles against CE,
 * so the calls go through reflection.
 */
public final class UpgradeCompat {

    private static Class<?> managerClass;
    private static Method scan;

    private UpgradeCompat() {
    }

    public static Object create() {
        try {
            Class<?> clazz = Class.forName("com.hbm.inventory.UpgradeManager");
            return clazz.getConstructor().newInstance();
        } catch(Throwable ignored) {
            try {
                Class<?> clazz = Class.forName("com.hbm.inventory.UpgradeManagerNT");
                return clazz.getConstructor(net.minecraft.tileentity.TileEntity.class).newInstance(new Object[]{null});
            } catch(Throwable t) {
                com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not create upgrade manager", t);
                return null;
            }
        }
    }

    public static void check(Object manager, IItemHandler inventory, int from, int to) {
        if(manager == null) return;

        try {
            if(scan == null) {
                Class<?> clazz = manager.getClass();
                try {
                    scan = clazz.getMethod("eval", IItemHandler.class, int.class, int.class);
                } catch(NoSuchMethodException e) {
                    scan = clazz.getMethod("checkSlots", IItemHandler.class, int.class, int.class);
                }
            }
            scan.invoke(manager, inventory, from, to);
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not scan upgrade slots", t);
        }
    }

    public static int getLevel(Object manager, Enum<?> type) {
        if(manager == null || type == null) return 0;

        try {
            Method method = manager.getClass().getMethod("getLevel", type.getClass());
            Object result = method.invoke(manager, type);
            return result instanceof Integer value ? value : 0;
        } catch(Throwable ignored) {
            return 0;
        }
    }
}
