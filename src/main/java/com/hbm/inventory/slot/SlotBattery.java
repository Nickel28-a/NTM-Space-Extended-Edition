package com.hbm.inventory.slot;

import com.hbm.api.energymk2.IBatteryItem;
import com.hbm.items.ModItems;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class SlotBattery extends SlotItemHandler {

    public SlotBattery(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition);
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem() instanceof IBatteryItem || stack.getItem() == ModItems.battery_creative);
    }
}
