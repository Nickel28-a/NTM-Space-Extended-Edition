package com.hbm.util;

import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import sun.misc.Unsafe;

import java.lang.reflect.Field;

public class MutableVec3d extends Vec3d implements Cloneable {

    private static final Unsafe UNSAFE;
    private static final long X_OFF;
    private static final long Y_OFF;
    private static final long Z_OFF;

    static {
        Unsafe unsafe = null;
        long xOff = -1L;
        long yOff = -1L;
        long zOff = -1L;
        try {
            Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            unsafe = (Unsafe) unsafeField.get(null);
            xOff = unsafe.objectFieldOffset(Vec3d.class.getDeclaredField("x"));
            yOff = unsafe.objectFieldOffset(Vec3d.class.getDeclaredField("y"));
            zOff = unsafe.objectFieldOffset(Vec3d.class.getDeclaredField("z"));
        } catch (Throwable ignored) {
            unsafe = null;
        }
        UNSAFE = unsafe;
        X_OFF = xOff;
        Y_OFF = yOff;
        Z_OFF = zOff;
    }

    public MutableVec3d() {
        this(0.0D, 0.0D, 0.0D);
    }

    public MutableVec3d(double x, double y, double z) {
        super(x, y, z);
    }

    public MutableVec3d(Vec3d vec) {
        this(vec.x, vec.y, vec.z);
    }

    public static MutableVec3d fromPitchYawMutable(Vec2f vec) {
        return fromPitchYawMutable(vec.x, vec.y);
    }

    public static MutableVec3d fromPitchYawMutable(float pitch, float yaw) {
        return new MutableVec3d(Vec3d.fromPitchYaw(pitch, yaw));
    }

    public MutableVec3d set(double x, double y, double z) {
        if (UNSAFE != null) {
            UNSAFE.putDouble(this, X_OFF, x);
            UNSAFE.putDouble(this, Y_OFF, y);
            UNSAFE.putDouble(this, Z_OFF, z);
            return this;
        }
        return new MutableVec3d(x, y, z);
    }

    public MutableVec3d set(Vec3d vec) {
        return set(vec.x, vec.y, vec.z);
    }

    public MutableVec3d setX(double x) {
        return set(x, this.y, this.z);
    }

    public MutableVec3d setY(double y) {
        return set(this.x, y, this.z);
    }

    public MutableVec3d setZ(double z) {
        return set(this.x, this.y, z);
    }

    public MutableVec3d zero() {
        return set(0.0D, 0.0D, 0.0D);
    }

    public MutableVec3d addSelf(double x, double y, double z) {
        return set(this.x + x, this.y + y, this.z + z);
    }

    public MutableVec3d addSelf(Vec3d vec) {
        return addSelf(vec.x, vec.y, vec.z);
    }

    public MutableVec3d subSelf(double x, double y, double z) {
        return set(this.x - x, this.y - y, this.z - z);
    }

    public MutableVec3d subSelf(Vec3d vec) {
        return subSelf(vec.x, vec.y, vec.z);
    }

    public MutableVec3d scaleSelf(double factor) {
        return set(this.x * factor, this.y * factor, this.z * factor);
    }

    public MutableVec3d mulAddSelf(double factor, Vec3d vec) {
        return addSelf(vec.x * factor, vec.y * factor, vec.z * factor);
    }

    public MutableVec3d normalizeSelf() {
        return set(normalize());
    }

    public MutableVec3d rotateYawSelf(float yaw) {
        return set(rotateYaw(yaw));
    }

    public MutableVec3d rotatePitchSelf(float pitch) {
        return set(rotatePitch(pitch));
    }

    public MutableVec3d rotateRollSelf(float roll) {
        return set(rotateRoll(roll));
    }

    public MutableVec3d rotateYawSelf(double yaw) {
        return rotateYawSelf((float) yaw);
    }

    public MutableVec3d rotatePitchSelf(double pitch) {
        return rotatePitchSelf((float) pitch);
    }

    public MutableVec3d rotateRollSelf(double roll) {
        return rotateRollSelf((float) roll);
    }

    public MutableVec3d lerpSelf(Vec3d to, double factor) {
        return set(lerp(to, factor));
    }

    @Override
    public MutableVec3d add(double x, double y, double z) {
        return new MutableVec3d(this.x + x, this.y + y, this.z + z);
    }

    @Override
    public MutableVec3d add(Vec3d vec) {
        return add(vec.x, vec.y, vec.z);
    }

    @Override
    public MutableVec3d subtract(double x, double y, double z) {
        return new MutableVec3d(this.x - x, this.y - y, this.z - z);
    }

    @Override
    public MutableVec3d subtract(Vec3d vec) {
        return subtract(vec.x, vec.y, vec.z);
    }

    @Override
    public MutableVec3d scale(double factor) {
        return new MutableVec3d(this.x * factor, this.y * factor, this.z * factor);
    }

    @Override
    public MutableVec3d normalize() {
        double length = MathHelper.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
        return length < 1.0E-4D ? new MutableVec3d(0.0D, 0.0D, 0.0D) : new MutableVec3d(this.x / length, this.y / length, this.z / length);
    }

    @Override
    public MutableVec3d crossProduct(Vec3d vec) {
        return new MutableVec3d(this.y * vec.z - this.z * vec.y, this.z * vec.x - this.x * vec.z, this.x * vec.y - this.y * vec.x);
    }

    @Override
    public MutableVec3d rotateYaw(float yaw) {
        return new MutableVec3d(super.rotateYaw(yaw));
    }

    @Override
    public MutableVec3d rotatePitch(float pitch) {
        return new MutableVec3d(super.rotatePitch(pitch));
    }

    public MutableVec3d rotateRoll(float roll) {
        double cos = MathHelper.cos(roll);
        double sin = MathHelper.sin(roll);
        return new MutableVec3d(this.x * cos - this.y * sin, this.y * cos + this.x * sin, this.z);
    }

    public MutableVec3d rotateYaw(double yaw) {
        return rotateYaw((float) yaw);
    }

    public MutableVec3d rotatePitch(double pitch) {
        return rotatePitch((float) pitch);
    }

    public MutableVec3d rotateRoll(double roll) {
        return rotateRoll((float) roll);
    }

    public MutableVec3d lerp(Vec3d to, double factor) {
        return new MutableVec3d(this.x + (to.x - this.x) * factor, this.y + (to.y - this.y) * factor, this.z + (to.z - this.z) * factor);
    }

    public Vec3i toVec3i() {
        return new Vec3i(this.x, this.y, this.z);
    }

    public Vec3d toImmutable() {
        return new Vec3d(this.x, this.y, this.z);
    }

    @Override
    public MutableVec3d clone() {
        return new MutableVec3d(this);
    }
}
