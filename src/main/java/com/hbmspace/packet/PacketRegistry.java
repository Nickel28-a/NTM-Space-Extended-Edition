package com.hbmspace.packet;

import com.hbm.util.CompatExternal;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.packet.toclient.BufPacket;
import com.hbmspace.packet.toclient.EntityBufPacket;
import com.hbmspace.packet.toclient.ExtPropSpacePacket;
import com.hbmspace.packet.toclient.TransporterLinkerPacket;
import com.hbmspace.packet.toserver.GuiLayerPacket;
import com.hbmspace.packet.toserver.SatActivatePacket;
import net.minecraftforge.fml.relauncher.Side;

import com.hbmspace.lib.PacketDispatcherCompat;

public final class PacketRegistry {

    public static void preInit() {
        CompatExternal.registerPacketRegisterListener(i -> {
            PacketDispatcherCompat.registerMessage(AuxParticlePacketNT.Handler.class, AuxParticlePacketNT.class, i++, Side.CLIENT);
            PacketDispatcherCompat.registerMessage(BufPacket.Handler.class, BufPacket.class, i++, Side.CLIENT);
            PacketDispatcherCompat.registerMessage(ExtPropSpacePacket.Handler.class, ExtPropSpacePacket.class, i++, Side.CLIENT);
            PacketDispatcherCompat.registerMessage(GuiLayerPacket.Handler.class, GuiLayerPacket.class, i++, Side.SERVER);
            PacketDispatcherCompat.registerMessage(TransporterLinkerPacket.Handler.class, TransporterLinkerPacket.class, i++, Side.CLIENT);
            PacketDispatcherCompat.registerMessage(EntityBufPacket.Handler.class, EntityBufPacket.class, i++, Side.CLIENT);
            PacketDispatcherCompat.registerMessage(SatActivatePacket.Handler.class, SatActivatePacket.class, i++, Side.SERVER);
            return i;
        });
    }
}
