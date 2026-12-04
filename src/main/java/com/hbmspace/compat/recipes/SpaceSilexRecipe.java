package com.hbmspace.compat.recipes;

import com.hbm.util.WeightedRandomObject;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** CE-style SILEX recipe builder, consumed by {@link SpaceSilex}. */
public class SpaceSilexRecipe {

    final int fluidProduced;
    final int fluidConsumed;
    /** CE passed an int here, which matched the EnumWavelengths ordinal. */
    final int wavelength;
    final List<Object> outputs = new ArrayList<>();

    public SpaceSilexRecipe(int fluidProduced, int fluidConsumed, int wavelength) {
        this.fluidProduced = fluidProduced;
        this.fluidConsumed = fluidConsumed;
        this.wavelength = wavelength;
    }

    public SpaceSilexRecipe addOut(ItemStack stack, int weight) {
        outputs.add(new WeightedRandomObject(stack, weight));
        return this;
    }

    public SpaceSilexRecipe addOut(WeightedRandomObject object) {
        outputs.add(object);
        return this;
    }

    public SpaceSilexRecipe addOutAll(List<WeightedRandomObject> objects) {
        outputs.addAll(objects);
        return this;
    }
}
