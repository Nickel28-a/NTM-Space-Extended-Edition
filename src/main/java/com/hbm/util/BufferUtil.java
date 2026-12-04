package com.hbm.util;

import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.network.ByteBufUtils;

import java.nio.charset.StandardCharsets;

public class BufferUtil {

    private static final int DEFAULT_MAX_STRING_BYTES = 32767;

    public static void writeVarInt(ByteBuf buf, int value) {
        while ((value & -128) != 0) {
            buf.writeByte(value & 127 | 128);
            value >>>= 7;
        }
        buf.writeByte(value);
    }

    public static int readVarInt(ByteBuf buf) {
        int value = 0;
        int shift = 0;
        byte read;
        do {
            read = buf.readByte();
            value |= (read & 127) << shift;
            shift += 7;
            if (shift > 35) {
                throw new RuntimeException("VarInt too big");
            }
        } while ((read & 128) == 128);
        return value;
    }

    public static void writeZigZagVarInt(ByteBuf buf, int value) {
        writeVarInt(buf, (value << 1) ^ (value >> 31));
    }

    public static int readZigZagVarInt(ByteBuf buf) {
        int value = readVarInt(buf);
        return (value >>> 1) ^ -(value & 1);
    }

    public static void writeString(ByteBuf buf, String value) {
        if (value == null) {
            value = "";
        }
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        writeVarInt(buf, bytes.length);
        buf.writeBytes(bytes);
    }

    public static String readString(ByteBuf buf) {
        return readString(buf, DEFAULT_MAX_STRING_BYTES);
    }

    public static String readString(ByteBuf buf, int maxBytes) {
        int length = readVarInt(buf);
        if (length < 0 || length > maxBytes) {
            throw new RuntimeException("String length out of bounds: " + length);
        }
        String value = buf.toString(buf.readerIndex(), length, StandardCharsets.UTF_8);
        buf.readerIndex(buf.readerIndex() + length);
        return value;
    }

    public static void writeIntArray(ByteBuf buf, int[] array) {
        writeVarInt(buf, array.length);
        for (int value : array) {
            buf.writeInt(value);
        }
    }

    public static int[] readIntArray(ByteBuf buf) {
        int[] array = new int[readVarInt(buf)];
        for (int i = 0; i < array.length; i++) {
            array[i] = buf.readInt();
        }
        return array;
    }

    public static void writeVec3(ByteBuf buf, Vec3d vec) {
        buf.writeDouble(vec.x);
        buf.writeDouble(vec.y);
        buf.writeDouble(vec.z);
    }

    public static Vec3d readVec3(ByteBuf buf) {
        return new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void writeNBT(ByteBuf buf, NBTTagCompound nbt) {
        ByteBufUtils.writeTag(buf, nbt);
    }

    public static NBTTagCompound readNBT(ByteBuf buf) {
        return ByteBufUtils.readTag(buf);
    }

    public static void writeItemStack(ByteBuf buf, ItemStack stack) {
        new PacketBuffer(buf).writeItemStack(stack);
    }

    public static ItemStack readItemStack(ByteBuf buf) {
        try {
            return new PacketBuffer(buf).readItemStack();
        } catch (Exception e) {
            throw new RuntimeException("Could not read ItemStack", e);
        }
    }

    public static void writePosCompact(ByteBuf buf, int x, int y, int z) {
        buf.writeLong(new BlockPos(x, y, z).toLong());
    }

    public static long readPosCompact(ByteBuf buf) {
        return buf.readLong();
    }

    public static void writeStringStable(ByteBuf buf, String value) {
        writeString(buf, value);
    }

    public static String readStringStable(ByteBuf buf) {
        return readString(buf);
    }

    public static int utf8Bytes(CharSequence sequence) {
        return utf8Bytes(sequence, 0, sequence.length());
    }

    public static int utf8Bytes(CharSequence sequence, int start, int end) {
        return sequence.subSequence(start, end).toString().getBytes(StandardCharsets.UTF_8).length;
    }
}
