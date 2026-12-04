package com.hbmspace.util;

import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Random;

/**
 * HBM Extended removed the CE particle helper registry ({@code com.hbm.particle.helper.ParticleCreators}).
 * The addon's effect packets still looked it up on every effect, which is a NoClassDefFoundError.
 *
 * Returns false when the helper (or the requested particle type) is unavailable, so the caller can
 * fall back to its own particle switch.
 */
public final class ParticleCompat {

    private ParticleCompat() {
    }

    @SuppressWarnings("unchecked")
    public static boolean makeParticle(String type, World world, EntityPlayer player, TextureManager textures,
                                       Random rand, double x, double y, double z, NBTTagCompound data) {
        try {
            Class<?> registry = Class.forName("com.hbm.particle.helper.ParticleCreators", false, ParticleCompat.class.getClassLoader());
            Field field = registry.getField("particleCreators");
            Object value = field.get(null);

            if(!(value instanceof Map<?, ?> map)) return false;

            Object creator = ((Map<Object, Object>) map).get(type);
            if(creator == null) return false;

            Method make = creator.getClass().getMethod("makeParticle",
                    World.class, EntityPlayer.class, TextureManager.class, Random.class,
                    double.class, double.class, double.class, NBTTagCompound.class);
            make.invoke(creator, world, player, textures, rand, x, y, z, data);
            return true;
        } catch(Throwable ignored) {
            return false;
        }
    }
}
