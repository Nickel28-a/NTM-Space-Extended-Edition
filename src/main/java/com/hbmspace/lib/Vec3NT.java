package com.hbmspace.lib;

import net.minecraft.util.math.Vec3d;

public class Vec3NT {

    public double x;
    public double y;
    public double z;

    public Vec3NT(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vec3NT(Vec3NT vec) {
        this(vec.x, vec.y, vec.z);
    }

    public Vec3NT(Vec3d vec) {
        this(vec.x, vec.y, vec.z);
    }

    public static Vec3NT from(Vec3d vec) {
        return new Vec3NT(vec);
    }

    public Vec3NT add(double x, double y, double z) {
        this.x += x;
        this.y += y;
        this.z += z;
        return this;
    }

    public Vec3NT multiply(double factor) {
        this.x *= factor;
        this.y *= factor;
        this.z *= factor;
        return this;
    }

    public Vec3NT rotateAroundXDeg(double degrees) {
        return rotateAroundXRad(Math.toRadians(degrees));
    }

    public Vec3NT rotateAroundXRad(double radians) {
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        double nextY = this.y * cos - this.z * sin;
        double nextZ = this.y * sin + this.z * cos;
        this.y = nextY;
        this.z = nextZ;
        return this;
    }

    public Vec3NT rotateAroundYRad(double radians) {
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        double nextX = this.x * cos + this.z * sin;
        double nextZ = this.z * cos - this.x * sin;
        this.x = nextX;
        this.z = nextZ;
        return this;
    }

    public Vec3d toVec3d() {
        return new Vec3d(this.x, this.y, this.z);
    }
}
