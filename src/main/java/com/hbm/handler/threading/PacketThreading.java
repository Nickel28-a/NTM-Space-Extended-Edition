package com.hbm.handler.threading;

import com.hbmspace.lib.PacketDispatcherCompat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public final class PacketThreading {
    private PacketThreading() {
    }

    public static void init() {
    }

    public static void createSendToDimensionThreadedPacket(IMessage packet, int dimension) {
        PacketDispatcherCompat.sendToDimension(packet, dimension);
    }

    public static void createAllAroundThreadedPacket(IMessage packet, NetworkRegistry.TargetPoint target) {
        PacketDispatcherCompat.sendToAllAround(packet, target);
    }

    public static void createSendToAllTrackingThreadedPacket(IMessage packet, NetworkRegistry.TargetPoint target) {
        PacketDispatcherCompat.sendToAllTracking(packet, target);
    }

    public static void createSendToAllTrackingThreadedPacket(IMessage packet, Entity entity) {
        PacketDispatcherCompat.sendToAllTracking(packet, entity);
    }

    public static void createSendToThreadedPacket(IMessage packet, EntityPlayerMP player) {
        PacketDispatcherCompat.sendTo(packet, player);
    }

    public static void createSendToAllThreadedPacket(IMessage packet) {
        PacketDispatcherCompat.sendToAll(packet);
    }

    public static void createSendToServerThreadedPacket(IMessage packet) {
        PacketDispatcherCompat.sendToServer(packet);
    }

    public static int getPoolSize() {
        return -1;
    }

    public static int getCorePoolSize() {
        return -1;
    }

    public static int getActiveCount() {
        return -1;
    }

    public static int getMaximumPoolSize() {
        return -1;
    }

    public static int getThreadPoolQueueSize() {
        return -1;
    }

    public static int getQueueSize() {
        return -1;
    }

    public static boolean isMultiThreaded() {
        return false;
    }

    public static long getTotalCount() {
        return 0L;
    }

    public static long getNanosWaited() {
        return 0L;
    }
}
