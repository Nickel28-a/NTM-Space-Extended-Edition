package com.hbmspace.util;

import com.hbm.lib.ForgeDirection;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Random;

public final class HbmMathCompat {

    private static final Random RAND = new Random();

    private HbmMathCompat() {
    }

    public static boolean getBlink() {
        return (System.currentTimeMillis() / 500L) % 2L == 0L;
    }

    public static int[] intCollectionToArray(Collection<Integer> values) {
        int[] result = new int[values.size()];
        int index = 0;
        for (Integer value : values) {
            result[index++] = value == null ? 0 : value;
        }
        return result;
    }

    public static double roundDecimal(double value, int places) {
        return BigDecimal.valueOf(value).setScale(places, RoundingMode.HALF_UP).doubleValue();
    }

    public static ForgeDirection[] getShuffledDirs() {
        ForgeDirection[] dirs = ForgeDirection.VALID_DIRECTIONS.clone();
        for (int i = dirs.length - 1; i > 0; i--) {
            int j = RAND.nextInt(i + 1);
            ForgeDirection tmp = dirs[i];
            dirs[i] = dirs[j];
            dirs[j] = tmp;
        }
        return dirs;
    }

    public static double sps(double value) {
        return Math.sin(value * value);
    }

    public static int min(int... values) {
        if (values.length == 0) {
            return 0;
        }

        int min = values[0];
        for (int value : values) {
            if (value < min) {
                min = value;
            }
        }
        return min;
    }

    public static double lerp(double progress, double start, double end) {
        return start + progress * (end - start);
    }

    public static double clampedLerp(double start, double end, double progress) {
        return lerp(MathHelper.clamp(progress, 0.0D, 1.0D), start, end);
    }

    public static double clerp(double progress, double start, double end) {
        double diff = (end - start) % 360.0D;
        if (diff < -180.0D) {
            diff += 360.0D;
        }
        if (diff >= 180.0D) {
            diff -= 360.0D;
        }
        return start + progress * diff;
    }

    public static double perlinFade(double value) {
        return value * value * value * (value * (value * 6.0D - 15.0D) + 10.0D);
    }

    public static double perlinFadeDerivative(double value) {
        return 30.0D * value * value * (value - 1.0D) * (value - 1.0D);
    }

    public static double lerp2(double deltaX, double deltaY, double val00, double val10, double val01, double val11) {
        return lerp(deltaY, lerp(deltaX, val00, val10), lerp(deltaX, val01, val11));
    }

    public static double lerp3(double deltaX, double deltaY, double deltaZ, double val000, double val100, double val010,
            double val110, double val001, double val101, double val011, double val111) {
        return lerp(deltaZ, lerp2(deltaX, deltaY, val000, val100, val010, val110),
                lerp2(deltaX, deltaY, val001, val101, val011, val111));
    }

    public static double lerpFromProgress(double value, double fromMin, double fromMax, double toMin, double toMax) {
        if (fromMax == fromMin) {
            return toMin;
        }
        return lerp((value - fromMin) / (fromMax - fromMin), toMin, toMax);
    }

    public static Vec3d getDirectionFromAxisAngle(float pitch, float yaw, double length) {
        float pitchRad = pitch * 0.017453292F;
        float yawRad = yaw * 0.017453292F;
        double x = -MathHelper.sin(yawRad) * MathHelper.cos(pitchRad) * length;
        double y = -MathHelper.sin(pitchRad) * length;
        double z = MathHelper.cos(yawRad) * MathHelper.cos(pitchRad) * length;
        return new Vec3d(x, y, z);
    }
}
