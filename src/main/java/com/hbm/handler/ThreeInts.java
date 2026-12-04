package com.hbm.handler;

import com.hbm.lib.ForgeDirection;

public class ThreeInts implements Comparable<ThreeInts> {

    public int x;
    public int y;
    public int z;

    public ThreeInts(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public int hashCode() {
        int result = 1;
        result = 31 * result + x;
        result = 31 * result + y;
        result = 31 * result + z;
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ThreeInts other = (ThreeInts) obj;
        return x == other.x && y == other.y && z == other.z;
    }

    @Override
    public int compareTo(ThreeInts other) {
        return equals(other) ? 0 : 1;
    }

    public ThreeInts getPositionAtOffset(int x, int y, int z) {
        return new ThreeInts(this.x + x, this.y + y, this.z + z);
    }

    public ThreeInts getPositionAtOffset(ForgeDirection direction) {
        return new ThreeInts(x + direction.offsetX, y + direction.offsetY, z + direction.offsetZ);
    }

    public double getDistanceSquared(ThreeInts other) {
        int dx = x - other.x;
        int dy = y - other.y;
        int dz = z - other.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public double getDistance(ThreeInts other) {
        return Math.sqrt(getDistanceSquared(other));
    }
}
