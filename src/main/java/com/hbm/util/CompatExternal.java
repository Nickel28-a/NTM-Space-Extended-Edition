package com.hbm.util;

import com.hbm.api.fluidmk2.IFluidRegisterListener;
import com.hbm.api.network.IPacketRegisterListener;
import com.hbm.api.recipe.IRecipeRegisterListener;
import com.hbm.blocks.BlockDummyable;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BiFunction;

public class CompatExternal {
    public static Set<Class> turretTargetPlayer = new HashSet<>();
    public static Set<Class> turretTargetFriendly = new HashSet<>();
    public static Set<Class> turretTargetHostile = new HashSet<>();
    public static Set<Class> turretTargetMachine = new HashSet<>();
    public static Set<Class> turretTargetBlacklist = new HashSet<>();
    public static HashMap<Class, BiFunction<Entity, Object, Integer>> turretTargetCondition = new HashMap<>();

    private static int nextPacketId = 180;

    public static TileEntity getCoreFromPos(IBlockAccess world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();

        if(block instanceof BlockDummyable) {
            BlockPos core = ((BlockDummyable) block).findCore(world, pos);
            if(core != null) {
                TileEntity tile = world.getTileEntity(core);
                if(tile != null) {
                    return tile;
                }
            }
        }

        return world.getTileEntity(pos);
    }

    public static long getBufferedPowerFromTile(TileEntity tile) {
        return 0L;
    }

    public static long getMaxPowerFromTile(TileEntity tile) {
        return 0L;
    }

    public static int getEnergyPriorityFromTile(TileEntity tile) {
        return 0;
    }

    public static ArrayList<Object[]> getFluidInfoFromTile(TileEntity tile) {
        return new ArrayList<>();
    }

    public static void registerTurretTargetSimple(Class clazz, int type) {
        if(type == 0) turretTargetPlayer.add(clazz);
        if(type == 1) turretTargetFriendly.add(clazz);
        if(type == 2) turretTargetHostile.add(clazz);
        if(type == 3) turretTargetMachine.add(clazz);
    }

    public static void registerTurretTargetBlacklist(Class clazz) {
        turretTargetBlacklist.add(clazz);
    }

    public static void registerTurretTargetingCondition(Class clazz, BiFunction<Entity, Object, Integer> function) {
        turretTargetCondition.put(clazz, function);
    }

    public static void registerRecipeRegisterListener(IRecipeRegisterListener listener) {
    }

    public static void registerFluidRegisterListener(IFluidRegisterListener listener) {
    }

    public static void registerPacketRegisterListener(IPacketRegisterListener listener) {
        if(listener != null) {
            nextPacketId = listener.registerPackets(nextPacketId);
        }
    }
}
