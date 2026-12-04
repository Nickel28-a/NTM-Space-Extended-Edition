package com.hbm.inventory.slot;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class SlotCraftingOutput extends SlotItemHandler {

    private final EntityPlayer player;
    private int craftBuffer;

    public SlotCraftingOutput(EntityPlayer player, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition);
        this.player = player;
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return false;
    }

    @Override
    public ItemStack decrStackSize(int amount) {
        ItemStack stack = super.decrStackSize(amount);
        if (!stack.isEmpty()) {
            craftBuffer += stack.getCount();
        }
        return stack;
    }

    @Override
    public ItemStack onTake(EntityPlayer player, ItemStack stack) {
        onCrafting(stack);
        return super.onTake(player, stack);
    }

    @Override
    protected void onCrafting(ItemStack stack, int amount) {
        craftBuffer += amount;
        onCrafting(stack);
    }

    @Override
    protected void onCrafting(ItemStack stack) {
        stack.onCrafting(player.world, player, craftBuffer);
        craftBuffer = 0;
        checkAchievements(player, stack);
    }

    public static void checkAchievements(EntityPlayer player, ItemStack stack) {
        if (!stack.isEmpty()) {
            stack.getItem().onCreated(stack, player.world, player);
        }
    }
}
