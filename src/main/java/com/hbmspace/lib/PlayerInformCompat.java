package com.hbmspace.lib;

import com.hbm.packet.PacketDispatcher;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

import java.lang.reflect.Constructor;

public final class PlayerInformCompat {

    private static final Constructor<?> LEGACY_COMPONENT_MILLIS = findConstructor(
            "com.hbm.packet.toclient.PlayerInformPacketLegacy",
            ITextComponent.class, int.class, int.class
    );
    private static final Constructor<?> LEGACY_COMPONENT = findConstructor(
            "com.hbm.packet.toclient.PlayerInformPacketLegacy",
            ITextComponent.class, int.class
    );
    private static final Constructor<?> MODERN_STRING = findConstructor(
            "com.hbm.packet.PlayerInformPacket",
            String.class
    );

    private PlayerInformCompat() {
    }

    public static void send(ITextComponent component, int id, EntityPlayerMP player) {
        send(component, id, 3000, player);
    }

    public static void send(ITextComponent component, int id, int millis, EntityPlayerMP player) {
        IMessage packet = makePacket(component, id, millis);
        if (packet != null) {
            PacketDispatcher.sendTo(packet, player);
        }
    }

    private static IMessage makePacket(ITextComponent component, int id, int millis) {
        try {
            if (LEGACY_COMPONENT_MILLIS != null) {
                return (IMessage) LEGACY_COMPONENT_MILLIS.newInstance(component, id, millis);
            }
            if (LEGACY_COMPONENT != null) {
                return (IMessage) LEGACY_COMPONENT.newInstance(component, id);
            }
            if (MODERN_STRING != null) {
                return (IMessage) MODERN_STRING.newInstance(component.getFormattedText());
            }
        } catch (ReflectiveOperationException ignored) {
        }

        return null;
    }

    private static Constructor<?> findConstructor(String className, Class<?>... parameterTypes) {
        try {
            Class<?> clazz = Class.forName(className, false, PlayerInformCompat.class.getClassLoader());
            Constructor<?> constructor = clazz.getConstructor(parameterTypes);
            constructor.setAccessible(true);
            return constructor;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}
