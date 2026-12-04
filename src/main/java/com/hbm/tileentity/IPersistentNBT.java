package com.hbm.tileentity;

import com.hbm.api.tile.IWorldRenameable;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorldNameable;
import net.minecraft.world.World;

public interface IPersistentNBT {

    String NBT_PERSISTENT_KEY = "persistent";

    static boolean breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity tile = world.getTileEntity(pos);
        boolean dropped = false;

        if(tile instanceof IPersistentNBT) {
            IPersistentNBT persistent = (IPersistentNBT) tile;
            if(persistent.shouldDrop()) {
                ItemStack stack = new ItemStack(Item.getItemFromBlock(state.getBlock()), 1, state.getBlock().damageDropped(state));
                NBTTagCompound data = new NBTTagCompound();
                persistent.writeNBT(data);
                if(!data.isEmpty()) stack.setTagCompound(data);

                if(tile instanceof IWorldNameable) {
                    IWorldNameable nameable = (IWorldNameable) tile;
                    if(nameable.hasCustomName()) {
                        stack.setStackDisplayName(nameable.getName());
                        if(tile instanceof IWorldRenameable) {
                            ((IWorldRenameable) tile).setCustomName("");
                        }
                    }
                }

                Block.spawnAsEntity(world, pos, stack);
                dropped = true;
            }
        }

        if(state.hasComparatorInputOverride()) {
            world.updateComparatorOutputLevel(pos, state.getBlock());
        }

        return dropped;
    }

    static void onBlockPlacedBy(World world, BlockPos pos, ItemStack stack) {
        TileEntity tile = world.getTileEntity(pos);

        if(!world.isRemote && stack.hasTagCompound() && tile instanceof IPersistentNBT) {
            ((IPersistentNBT) tile).readNBT(stack.getTagCompound());
        }

        if(stack.hasDisplayName() && tile instanceof IWorldRenameable) {
            ((IWorldRenameable) tile).setCustomName(stack.getDisplayName());
        }
    }

    static void onBlockHarvested(World world, BlockPos pos, EntityPlayer player) {
        if(player.capabilities.isCreativeMode) {
            TileEntity tile = world.getTileEntity(pos);
            if(tile instanceof IPersistentNBT) {
                ((IPersistentNBT) tile).setDestroyedByCreativePlayer();
            }
        }
    }

    default boolean shouldDrop() {
        return !isDestroyedByCreativePlayer();
    }

    default void setDestroyedByCreativePlayer() {
    }

    default boolean isDestroyedByCreativePlayer() {
        return false;
    }

    void writeNBT(NBTTagCompound nbt);

    void readNBT(NBTTagCompound nbt);
}
