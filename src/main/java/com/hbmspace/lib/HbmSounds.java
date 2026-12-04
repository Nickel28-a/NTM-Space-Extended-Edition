package com.hbmspace.lib;

import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundEvent;

/**
 * Sound events that NTM:CE exposed on {@code HBMSoundHandler} but that HBM Extended 3.x no longer has
 * (the field was removed or renamed). Direct field access compiled to {@code getstatic} blows up with
 * {@code NoSuchFieldError} - e.g. the rocket crashed the game the moment it started igniting.
 *
 * Every field resolves the original name first and falls back to a still-existing Extended sound, and
 * finally to a vanilla one, so a missing sound can never crash the game again.
 */
public final class HbmSounds {

    private static final String HANDLER = "com.hbm.lib.HBMSoundHandler";

    public static final SoundEvent rocketIgnition = byName(SoundEvents.ENTITY_GENERIC_EXPLODE, "rocketIgnition", "rocketTakeoff");
    public static final SoundEvent rocketFlyLight = byName(SoundEvents.ENTITY_FIREWORK_LAUNCH, "rocketFlyLight", "rocketEngine");
    public static final SoundEvent rocketFlyHeavy = byName(SoundEvents.ENTITY_FIREWORK_BLAST, "rocketFlyHeavy", "rocketEngine");

    public static final SoundEvent lpwstart = byName(SoundEvents.BLOCK_PISTON_EXTEND, "lpwstart", "reactorStart");
    public static final SoundEvent lpwstop = byName(SoundEvents.BLOCK_PISTON_CONTRACT, "lpwstop", "reactorStop");
    public static final SoundEvent lpwloop = byName(SoundEvents.BLOCK_FIRE_AMBIENT, "lpwloop", "turbofanOperate");

    public static final SoundEvent htrstart = byName(SoundEvents.BLOCK_PISTON_EXTEND, "htrstart", "reactorStart");
    public static final SoundEvent htrstop = byName(SoundEvents.BLOCK_PISTON_CONTRACT, "htrstop", "reactorStop");
    public static final SoundEvent htrloop = byName(SoundEvents.BLOCK_FIRE_AMBIENT, "htrloop", "turbofanOperate");

    public static final SoundEvent pipeFail = byName(SoundEvents.BLOCK_ANVIL_LAND, "pipeFail", "pipePlaced");
    public static final SoundEvent rumble = byName(SoundEvents.AMBIENT_CAVE, "rumble");
    public static final SoundEvent impact = byName(SoundEvents.ENTITY_GENERIC_BIG_FALL, "impact", "blockDebris");

    private HbmSounds() {
    }

    private static SoundEvent byName(SoundEvent fallback, String... names) {
        Class<?> handler;
        try {
            handler = Class.forName(HANDLER, true, HbmSounds.class.getClassLoader());
        } catch(Throwable ignored) {
            return fallback;
        }

        for(String name : names) {
            try {
                Object value = handler.getField(name).get(null);
                if(value instanceof SoundEvent sound) {
                    return sound;
                }
            } catch(Throwable ignored) {
            }
        }

        return fallback;
    }
}
