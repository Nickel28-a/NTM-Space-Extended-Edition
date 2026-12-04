package com.hbmspace.lib;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.NBTControlPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class PacketDispatcherCompat {
    private PacketDispatcherCompat() {
    }

    public static void registerMessage(Class<?> handler, Class<?> message, int discriminator, Side side) {
        invokeWrapper("registerMessage", handler, message, discriminator, side);
    }

    public static void sendToDimension(IMessage packet, int dimension) {
        invokeWrapper("sendToDimension", packet, dimension);
    }

    public static void sendToAllAround(IMessage packet, NetworkRegistry.TargetPoint target) {
        invokeWrapper("sendToAllAround", packet, target);
    }

    public static void sendToAllTracking(IMessage packet, NetworkRegistry.TargetPoint target) {
        invokeWrapper("sendToAllTracking", packet, target);
    }

    public static void sendToAllTracking(IMessage packet, Entity entity) {
        invokeWrapper("sendToAllTracking", packet, entity);
    }

    public static void sendTo(IMessage packet, EntityPlayerMP player) {
        invokeWrapper("sendTo", packet, player);
    }

    public static void sendToAll(IMessage packet) {
        invokeWrapper("sendToAll", packet);
    }

    public static void sendToServer(IMessage packet) {
        packet = convertLegacyServerPacket(packet);
        invokeWrapper("sendToServer", packet);
    }

    private static IMessage convertLegacyServerPacket(IMessage packet) {
        if (packet instanceof NBTControlPacket) {
            IMessage modern = createModernNbtControlPacket((NBTControlPacket) packet);
            if (modern != null) {
                return modern;
            }
        }
        return packet;
    }

    private static IMessage createModernNbtControlPacket(NBTControlPacket packet) {
        try {
            Class<?> modernPacket = Class.forName("com.hbm.packet.NBTControlPacket");
            Constructor<?> constructor = modernPacket.getConstructor(NBTTagCompound.class, BlockPos.class);
            Object instance = constructor.newInstance(packet.getNbt(), packet.getPos());
            return instance instanceof IMessage ? (IMessage) instance : null;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static void invokeWrapper(String methodName, Object... args) {
        Object wrapper = getWrapper();
        Method method = findMethod(wrapper.getClass(), methodName, args);
        if(method == null) {
            throw new IllegalStateException("Cannot find PacketDispatcher.wrapper method " + methodName);
        }

        try {
            method.setAccessible(true);
            method.invoke(wrapper, args);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to call PacketDispatcherCompat." + methodName, e);
        }
    }

    private static Object getWrapper() {
        try {
            Field field = PacketDispatcher.class.getDeclaredField("wrapper");
            field.setAccessible(true);
            return field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to access PacketDispatcher.wrapper", e);
        }
    }

    private static Method findMethod(Class<?> type, String name, Object[] args) {
        for(Method method : type.getMethods()) {
            if(method.getName().equals(name) && accepts(method.getParameterTypes(), args)) {
                return method;
            }
        }
        for(Method method : type.getDeclaredMethods()) {
            if(method.getName().equals(name) && accepts(method.getParameterTypes(), args)) {
                return method;
            }
        }
        return null;
    }

    private static boolean accepts(Class<?>[] parameterTypes, Object[] args) {
        if(parameterTypes.length != args.length) {
            return false;
        }

        for(int i = 0; i < parameterTypes.length; i++) {
            if(args[i] == null) {
                continue;
            }
            Class<?> parameterType = wrap(parameterTypes[i]);
            if(!parameterType.isAssignableFrom(args[i].getClass())) {
                return false;
            }
        }
        return true;
    }

    private static Class<?> wrap(Class<?> type) {
        if(!type.isPrimitive()) return type;
        if(type == int.class) return Integer.class;
        if(type == boolean.class) return Boolean.class;
        if(type == long.class) return Long.class;
        if(type == float.class) return Float.class;
        if(type == double.class) return Double.class;
        if(type == byte.class) return Byte.class;
        if(type == short.class) return Short.class;
        if(type == char.class) return Character.class;
        return type;
    }
}
