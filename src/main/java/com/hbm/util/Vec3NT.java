package com.hbm.util;

import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class Vec3NT extends MutableVec3d {

    public Vec3NT() {
        this(0.0D, 0.0D, 0.0D);
    }

    public static Vec3NT ZERO() {
        return new Vec3NT();
    }

    public Vec3NT(double x, double y, double z) {
        super(x, y, z);
    }

    public Vec3NT(Vec3d vec) {
        this(vec.x, vec.y, vec.z);
    }

    public Vec3NT(Vec3NT vec) {
        this(vec.x, vec.y, vec.z);
    }

    public static Vec3NT of(double x, double y, double z) {
        return new Vec3NT(x, y, z);
    }

    public static Vec3NT from(Vec3d vec) {
        return new Vec3NT(vec);
    }

    public static Vec3NT fromPitchYaw(Vec2f vec) {
        return fromPitchYaw(vec.x, vec.y);
    }

    public static Vec3NT fromPitchYaw(float pitch, float yaw) {
        return new Vec3NT(Vec3d.fromPitchYaw(pitch, yaw));
    }

    @Override
    public Vec3NT set(double x, double y, double z) {
        super.set(x, y, z);
        return this;
    }

    @Override
    public Vec3NT set(Vec3d vec) {
        return set(vec.x, vec.y, vec.z);
    }

    @Override
    public Vec3NT add(double x, double y, double z) {
        return new Vec3NT(this.x + x, this.y + y, this.z + z);
    }

    @Override
    public Vec3NT add(Vec3d vec) {
        return add(vec.x, vec.y, vec.z);
    }

    @Override
    public Vec3NT subtract(double x, double y, double z) {
        return new Vec3NT(this.x - x, this.y - y, this.z - z);
    }

    @Override
    public Vec3NT subtract(Vec3d vec) {
        return subtract(vec.x, vec.y, vec.z);
    }

    @Override
    public Vec3NT scale(double factor) {
        return new Vec3NT(this.x * factor, this.y * factor, this.z * factor);
    }

    public Vec3NT multiply(double factor) {
        return scale(factor);
    }

    public Vec3NT multiply(double x, double y, double z) {
        return new Vec3NT(this.x * x, this.y * y, this.z * z);
    }

    public Vec3NT addi(Vec3d vec) {
        return set(this.x + vec.x, this.y + vec.y, this.z + vec.z);
    }

    public Vec3NT addi(double x, double y, double z) {
        return set(this.x + x, this.y + y, this.z + z);
    }

    public double distanceTo(double x, double y, double z) {
        double dx = x - this.x;
        double dy = y - this.y;
        double dz = z - this.z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public Vec3NT rotateAroundXRad(double radians) {
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new Vec3NT(this.x, this.y * cos - this.z * sin, this.y * sin + this.z * cos);
    }

    public Vec3NT rotateAroundYRad(double radians) {
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new Vec3NT(this.x * cos + this.z * sin, this.y, this.z * cos - this.x * sin);
    }

    public Vec3NT rotateAroundZRad(double radians) {
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        return new Vec3NT(this.x * cos - this.y * sin, this.y * cos + this.x * sin, this.z);
    }

    public Vec3NT rotateAroundXDeg(double degrees) {
        return rotateAroundXRad(Math.toRadians(degrees));
    }

    public Vec3NT rotateAroundYDeg(double degrees) {
        return rotateAroundYRad(Math.toRadians(degrees));
    }

    public Vec3NT rotateAroundZDeg(double degrees) {
        return rotateAroundZRad(Math.toRadians(degrees));
    }

    public Vec3d toVec3d() {
        return new Vec3d(this.x, this.y, this.z);
    }

    @Override
    public Vec3NT clone() {
        return new Vec3NT(this);
    }

    @Override
    public String toString() {
        return "Vec3NT[" + this.x + ", " + this.y + ", " + this.z + "]";
    }
}
