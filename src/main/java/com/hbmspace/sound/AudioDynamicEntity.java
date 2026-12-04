package com.hbmspace.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.Entity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;

/**
 * Looped sound following an entity.
 *
 * Deliberately built on top of vanilla {@link MovingSound} instead of HBM's AudioDynamic: the CE and
 * Extended versions of that class disagree on both the constructor and the available methods
 * (setKeepAlive/getVolume/isPlaying vs setAttenuation only), so depending on it only leads to
 * NoSuchMethodError at runtime.
 */
public class AudioDynamicEntity extends MovingSound {

    protected Entity entity;
    private float volume = 1F;
    private float pitch = 1F;

    public AudioDynamicEntity(SoundEvent loc, SoundCategory cat, Entity entity) {
        super(loc, cat);
        this.entity = entity;
        this.repeat = true;
        this.repeatDelay = 0;
        this.attenuationType = ISound.AttenuationType.LINEAR;

        if(entity != null) {
            this.xPosF = (float) entity.posX;
            this.yPosF = (float) entity.posY;
            this.zPosF = (float) entity.posZ;
        }
    }

    public void setPosition(float x, float y, float z) {
        this.xPosF = x;
        this.yPosF = y;
        this.zPosF = z;
    }

    public void setVolume(float volume) {
        this.volume = volume;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public void start() {
        Minecraft.getMinecraft().getSoundHandler().playSound(this);
    }

    public void stop() {
        this.donePlaying = true;
    }

    @Override
    public void update() {
        if(entity == null || entity.isDead) {
            this.donePlaying = true;
            this.entity = null;
        }
    }

    @Override
    public float getXPosF() {
        return entity == null ? super.getXPosF() : (float) entity.posX;
    }

    @Override
    public float getYPosF() {
        return entity == null ? super.getYPosF() : (float) entity.posY;
    }

    @Override
    public float getZPosF() {
        return entity == null ? super.getZPosF() : (float) entity.posZ;
    }

    @Override
    public float getVolume() {
        return volume;
    }

    @Override
    public float getPitch() {
        return pitch;
    }
}
