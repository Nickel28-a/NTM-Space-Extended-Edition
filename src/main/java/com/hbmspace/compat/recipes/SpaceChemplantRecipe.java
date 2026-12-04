package com.hbmspace.compat.recipes;

import com.hbm.inventory.RecipesCommon;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** CE-style chemical plant recipe builder, consumed by {@link SpaceChemplant}. */
public class SpaceChemplantRecipe {

    final String name;
    int duration = 100;
    int power = 100;

    RecipesCommon.AStack[] inputItems = new RecipesCommon.AStack[0];
    com.hbm.inventory.fluid.FluidStack[] inputFluids = new com.hbm.inventory.fluid.FluidStack[0];
    ItemStack[] outputItems = new ItemStack[0];
    com.hbm.inventory.fluid.FluidStack[] outputFluids = new com.hbm.inventory.fluid.FluidStack[0];

    public SpaceChemplantRecipe(String name) {
        this.name = name;
    }

    public SpaceChemplantRecipe setup(int duration, int power) {
        this.duration = duration;
        this.power = power;
        return this;
    }

    /** CE used this to mark a recipe as unlocked by name; Extended has no equivalent. */
    public SpaceChemplantRecipe setupNamed(int duration, int power) {
        return setup(duration, power);
    }

    public SpaceChemplantRecipe inputItems(RecipesCommon.AStack... stacks) {
        this.inputItems = stacks == null ? new RecipesCommon.AStack[0] : stacks;
        return this;
    }

    public SpaceChemplantRecipe inputFluids(com.hbm.inventory.fluid.FluidStack... stacks) {
        this.inputFluids = stacks == null ? new com.hbm.inventory.fluid.FluidStack[0] : stacks;
        return this;
    }

    public SpaceChemplantRecipe outputItems(ItemStack... stacks) {
        this.outputItems = stacks == null ? new ItemStack[0] : stacks;
        return this;
    }

    public SpaceChemplantRecipe outputFluids(com.hbm.inventory.fluid.FluidStack... stacks) {
        this.outputFluids = stacks == null ? new com.hbm.inventory.fluid.FluidStack[0] : stacks;
        return this;
    }

    /** Only used by JEI in CE; Extended derives the icon from the outputs. */
    public SpaceChemplantRecipe setIcon(Item item, int meta) {
        return this;
    }

    public SpaceChemplantRecipe setPools(String pools) {
        return this;
    }

    public SpaceChemplantRecipe setGroup(String group, SpaceChemplant recipes) {
        return this;
    }

    public String getName() {
        return name;
    }

    /** Not used yet, kept for parity with the assembler builder. */
    public List<ItemStack> outputList() {
        List<ItemStack> list = new ArrayList<>();
        for(ItemStack stack : outputItems) if(stack != null && !stack.isEmpty()) list.add(stack);
        return list;
    }
}
