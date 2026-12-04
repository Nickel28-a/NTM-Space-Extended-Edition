package com.hbm.packet.toclient;

import com.hbm.main.MainRegistry;
import com.hbm.packet.threading.PrecompiledPacket;
import com.hbm.tileentity.IBufPacketReceiver;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class BufPacket extends PrecompiledPacket {
    private int x;
    private int y;
    private int z;
    private IBufPacketReceiver receiver;
    private ByteBuf buffer;

    public BufPacket() {
    }

    public BufPacket(int x, int y, int z, IBufPacketReceiver receiver) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.receiver = receiver;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
        this.buffer = buf.retainedSlice();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
        this.receiver.serialize(buf);
    }

    public static class Handler implements IMessageHandler<BufPacket, IMessage> {
        @Override
        public IMessage onMessage(BufPacket message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                try {
                    if (Minecraft.getMinecraft().world == null || message.buffer == null) {
                        return;
                    }

                    TileEntity tile = Minecraft.getMinecraft().world.getTileEntity(new BlockPos(message.x, message.y, message.z));
                    if (tile instanceof IBufPacketReceiver) {
                        ((IBufPacketReceiver) tile).deserialize(message.buffer);
                    }
                } catch (Exception e) {
                    MainRegistry.logger.warn("A BufPacket failed to be read.", e);
                } finally {
                    if (message.buffer != null) {
                        message.buffer.release();
                    }
                }
            });
            return null;
        }
    }
}
