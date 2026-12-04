package com.hbm.packet.toserver;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

/**
 * Compatibility alias for older NTM Space code.  Extended Edition 3.x moved
 * this packet from com.hbm.packet.toserver to com.hbm.packet.
 */
public class NBTControlPacket implements IMessage {

    private NBTTagCompound nbt;
    private int x;
    private int y;
    private int z;

    public NBTControlPacket() {
    }

    public NBTControlPacket(NBTTagCompound nbt, BlockPos pos) {
        this(nbt, pos.getX(), pos.getY(), pos.getZ());
    }

    public NBTControlPacket(NBTTagCompound nbt, int x, int y, int z) {
        this.nbt = nbt;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public NBTTagCompound getNbt() {
        return nbt;
    }

    public BlockPos getPos() {
        return new BlockPos(x, y, z);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
        this.nbt = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
        ByteBufUtils.writeTag(buf, nbt);
    }
}
