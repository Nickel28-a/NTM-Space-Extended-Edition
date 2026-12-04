package com.hbm.blocks.fluid;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;

/**
 * Compatibility stub for CE's fluid class that also carries a block. Extended dropped it, while the
 * bundled {@code com.hbm.inventory.fluid.Fluids} still constructs one for every fluid it registers.
 * A plain Forge fluid behaves exactly the same for tanks, pipes and JEI - the block is only needed
 * for placing the fluid in the world, which the addon never does.
 */
public class FluidNTM extends Fluid {

    public FluidNTM(String name, ResourceLocation still, ResourceLocation flowing, int color) {
        super(name, still, flowing);
        setColor(color);
    }
}
