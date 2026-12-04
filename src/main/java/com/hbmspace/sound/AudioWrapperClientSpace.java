package com.hbmspace.sound;

import com.hbm.sound.AudioWrapper;
import net.minecraft.entity.Entity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;

/**
 * Entity-bound looped sound.
 *
 * NTM:CE's AudioDynamic exposed setKeepAlive/getVolume/getPitch/isPlaying, HBM Extended's one only
 * has setPosition/setVolume/setPitch/start/stop. Calling the removed ones through the base type is a
 * NoSuchMethodError, so the state is tracked here instead.
 */
public class AudioWrapperClientSpace extends AudioWrapper {

    private AudioDynamicEntity sound;
    private float volume = 1F;
    private float pitch = 1F;
    private float range = 32F;
    private boolean playing;

    public AudioWrapperClientSpace(SoundEvent loc, SoundCategory cat, Entity entity) {
        // entity == null means a purely positional loop (rocket engine, machines, ...)
        if(loc != null && cat != null && (entity == null || !entity.isDead)) {
            sound = new AudioDynamicEntity(loc, cat, entity);
        }
    }

    @Override
    public void setKeepAlive(int keepAlive) {
        // Extended's AudioDynamic has no keep-alive counter; the sound lives until stopSound().
    }

    @Override
    public void keepAlive() {
        // see setKeepAlive
    }

    @Override
    public void updatePosition(float x, float y, float z) {
        if(sound != null) sound.setPosition(x, y, z);
    }

    @Override
    public void updateVolume(float volume) {
        this.volume = volume;
        if(sound != null) sound.setVolume(volume);
    }

    @Override
    public void updateRange(float range) {
        this.range = range;
    }

    @Override
    public void updatePitch(float pitch) {
        this.pitch = pitch;
        if(sound != null) sound.setPitch(pitch);
    }

    @Override
    public float getVolume() {
        return volume;
    }

    @Override
    public float getPitch() {
        return pitch;
    }

    public float getRange() {
        return range;
    }

    @Override
    public void startSound() {
        if(sound != null) {
            sound.start();
            playing = true;
        }
    }

    @Override
    public void stopSound() {
        if(sound != null) {
            sound.stop();
        }
        playing = false;
    }

    @Override
    public boolean isPlaying() {
        return playing;
    }
}
