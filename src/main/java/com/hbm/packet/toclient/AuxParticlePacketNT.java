package com.hbm.packet.toclient;

import com.hbm.main.MainRegistry;
import com.hbm.packet.threading.PrecompiledPacket;
import com.hbm.util.I18nUtil;
import com.hbmspace.util.SpaceParticleHandler;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.io.IOException;

public class AuxParticlePacketNT extends PrecompiledPacket {
    private NBTTagCompound nbt;

    public AuxParticlePacketNT() {
    }

    public AuxParticlePacketNT(NBTTagCompound nbt, BlockPos pos) {
        this(nbt, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
    }

    public AuxParticlePacketNT(NBTTagCompound nbt, double posX, double posY, double posZ) {
        this.nbt = nbt;
        if (this.nbt != null) {
            this.nbt.setDouble("posX", posX);
            this.nbt.setDouble("posY", posY);
            this.nbt.setDouble("posZ", posZ);
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer packetBuffer = new PacketBuffer(buf);
        try {
            this.nbt = packetBuffer.readCompoundTag();
        } catch (IOException e) {
            MainRegistry.logger.error("Failed to read NBT in AuxParticlePacketNT", e);
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        new PacketBuffer(buf).writeCompoundTag(this.nbt);
    }

    public static class Handler implements IMessageHandler<AuxParticlePacketNT, IMessage> {
        @Override
        public IMessage onMessage(AuxParticlePacketNT message, MessageContext ctx) {
            NBTTagCompound data = message.nbt;
            if (data == null) {
                return null;
            }

            Minecraft.getMinecraft().addScheduledTask(() -> {
                if (Minecraft.getMinecraft().world == null) {
                    return;
                }

                if (SpaceParticleHandler.test(data)) {
                    if (data.hasKey("label", 8)) {
                        data.setString("label", I18nUtil.resolveKey(data.getString("label")));
                    }
                    SpaceParticleHandler.handle(data);
                } else {
                    MainRegistry.proxy.effectNT(data);
                }
            });
            return null;
        }
    }
}
