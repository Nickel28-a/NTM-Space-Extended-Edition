package com.hbmspace.compat.recipes;

import com.hbm.inventory.fluid.FluidType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * HBM Extended only registers Forge fluids for its own set; the addon (and the CE fluid API it still
 * ships) knows many more types - vinyl, uranium bromide, aqueous copper, ... Without a Forge fluid
 * those recipes cannot be expressed at all, so missing ones are created on demand.
 *
 * Textures reuse the {@code hbm:blocks/forgefluid/<name>_still} convention; for types that never had
 * one the missing-texture icon is shown instead, which is cosmetic only.
 */
public final class SpaceFluids {

    private static final Map<String, Fluid> CREATED = new HashMap<>();

    private SpaceFluids() {
    }

    public static Fluid get(FluidType type) {
        if(type == null) return null;

        String name = type.getName().toLowerCase(Locale.ROOT);

        Fluid existing = FluidRegistry.getFluid(name);
        if(existing != null) return existing;

        Fluid cached = CREATED.get(name);
        if(cached != null) return cached;

        return CREATED.computeIfAbsent(name, key -> create(type, key));
    }

    private static Fluid create(FluidType type, String name) {
        // These fluids never shipped a texture in Extended, so reuse water and tint it: better than
        // the missing-texture checkerboard in JEI and fluid tanks.
        ResourceLocation still = new ResourceLocation("minecraft", "blocks/water_still");
        ResourceLocation flowing = new ResourceLocation("minecraft", "blocks/water_flowing");

        Fluid fluid = new SpaceFluid(name, still, flowing);
        try {
            fluid.setColor(type.getColor());
        } catch(Throwable ignored) {
        }

        try {
            FluidRegistry.registerFluid(fluid);
        } catch(Throwable t) {
            com.hbmspace.main.SpaceMain.logger.error("[hbmspace] could not register fluid " + name, t);
        }

        Fluid registered = FluidRegistry.getFluid(name);
        return registered != null ? registered : fluid;
    }

    /** Same trick the addon already uses for its own Forge fluids: keys live in {@code hbmfluid.*}. */
    private static class SpaceFluid extends Fluid {
        SpaceFluid(String name, ResourceLocation still, ResourceLocation flowing) {
            super(name, still, flowing);
        }

        @Override
        public String getUnlocalizedName() {
            return "hbmfluid." + getName();
        }
    }}
