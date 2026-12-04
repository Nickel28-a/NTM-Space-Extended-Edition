package com.hbm.inventory.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerBase extends Container {

    public final IItemHandler tile;

    public ContainerBase(InventoryPlayer playerInventory, IItemHandler tile) {
        this.tile = tile;
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return true;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = index >= 0 && index < this.inventorySlots.size() ? this.inventorySlots.get(index) : null;

        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            int machineSlots = tile != null ? tile.getSlots() : 0;

            if (index < machineSlots) {
                if (!this.mergeItemStack(stack, machineSlots, this.inventorySlots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.mergeItemStack(stack, 0, machineSlots, false)) {
                return ItemStack.EMPTY;
            }

            if (stack.isEmpty()) {
                slot.putStack(ItemStack.EMPTY);
            } else {
                slot.onSlotChanged();
            }
        }

        return result;
    }

    public void playerInv(InventoryPlayer inv, int x, int y) {
        playerInv(inv, x, y, y + 58);
    }

    /**
     * CE semantics: {@code x}/{@code y} is the top-left corner of the main inventory and
     * {@code hotbarY} is the Y of the hotbar row - not a slot size. Treating it as a slot size
     * (as an earlier revision of this port did) spreads the slots far outside the GUI, which made
     * the player inventory appear empty in the stardar, drive processor, war controller and
     * hydroponic GUIs.
     */
    public void playerInv(InventoryPlayer inv, int x, int y, int hotbarY) {
        addSlots(inv, 9, x, y, 3, 9);
        addSlots(inv, 0, x, hotbarY, 1, 9);
    }

    public void addSlots(InventoryPlayer inv, int from, int x, int y, int rows, int cols) {
        addSlots(inv, from, x, y, rows, cols, 18);
    }

    public void addSlots(InventoryPlayer inv, int from, int x, int y, int rows, int cols, int slotSize) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                addSlotToContainer(new Slot(inv, from + col + row * cols, x + col * slotSize, y + row * slotSize));
            }
        }
    }

    public void addSlots(IItemHandler inv, int from, int x, int y, int rows, int cols) {
        addSlots(inv, from, x, y, rows, cols, 18);
    }

    public void addSlots(IItemHandler inv, int from, int x, int y, int rows, int cols, int slotSize) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                addSlotToContainer(new SlotItemHandler(inv, from + col + row * cols, x + col * slotSize, y + row * slotSize));
            }
        }
    }

    public void addOutputSlots(EntityPlayer player, IItemHandler inv, int from, int x, int y, int rows, int cols) {
        addOutputSlots(player, inv, from, x, y, rows, cols, 18);
    }

    public void addOutputSlots(EntityPlayer player, IItemHandler inv, int from, int x, int y, int rows, int cols, int slotSize) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                addSlotToContainer(new com.hbm.inventory.slot.SlotCraftingOutput(player, inv, from + col + row * cols, x + col * slotSize, y + row * slotSize));
            }
        }
    }

    public void addTakeOnlySlots(IItemHandler inv, int from, int x, int y, int rows, int cols) {
        addTakeOnlySlots(inv, from, x, y, rows, cols, 18);
    }

    public void addTakeOnlySlots(IItemHandler inv, int from, int x, int y, int rows, int cols, int slotSize) {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                addSlotToContainer(new com.hbm.inventory.slot.SlotTakeOnly(inv, from + col + row * cols, x + col * slotSize, y + row * slotSize));
            }
        }
    }

    public boolean handleSmeltingTransfer(Slot slot, ItemStack stack, ItemStack original, int start, int end) {
        return !stack.isEmpty() && mergeItemStack(stack, start, end, false);
    }
}
