package com.hbmspace.util;

import com.hbm.blocks.ILookOverlay;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * HBM Extended 3.x changed {@code ILookOverlay.printHook} from
 * {@code (Pre, World, BlockPos)} (NTM:CE) to {@code (Pre, World, int, int, int)}.
 *
 * The addon is compiled against the CE API, so any direct interface call with a BlockPos resolves to
 * a method that no longer exists and blows up with {@code NoSuchMethodError} the moment the player
 * looks at an entity implementing the interface (e.g. a launched rocket).
 *
 * The classes themselves are fine - they carry a bridge method added by the build - so here we just
 * need to pick the right signature at runtime. Lookups are cached per class.
 */
public final class LookOverlayCompat {

    private static final Object ABSENT = new Object();
    private static final Map<Class<?>, Object> CACHE = new ConcurrentHashMap<>();

    private LookOverlayCompat() {
    }

    public static void printHook(ILookOverlay overlay, RenderGameOverlayEvent.Pre event, World world, BlockPos pos) {
        if(overlay == null || pos == null) return;

        Object cached = CACHE.computeIfAbsent(overlay.getClass(), LookOverlayCompat::find);
        if(!(cached instanceof Method method)) return;

        try {
            if(method.getParameterCount() == 5) {
                method.invoke(overlay, event, world, pos.getX(), pos.getY(), pos.getZ());
            } else {
                method.invoke(overlay, event, world, pos);
            }
        } catch(Throwable ignored) {
            // A broken tooltip must never take the render thread down.
        }
    }

    private static Object find(Class<?> type) {
        try {
            return type.getMethod("printHook", RenderGameOverlayEvent.Pre.class, World.class, int.class, int.class, int.class);
        } catch(NoSuchMethodException ignored) {
        }

        try {
            return type.getMethod("printHook", RenderGameOverlayEvent.Pre.class, World.class, BlockPos.class);
        } catch(NoSuchMethodException ignored) {
            return ABSENT;
        }
    }
}
