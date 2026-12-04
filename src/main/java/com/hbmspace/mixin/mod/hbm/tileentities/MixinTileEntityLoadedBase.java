package com.hbmspace.mixin.mod.hbm.tileentities;

import com.hbm.packet.toclient.BufPacket;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbmspace.lib.PacketDispatcherCompat;
import io.netty.buffer.ByteBuf;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = TileEntityLoadedBase.class, remap = false)
public abstract class MixinTileEntityLoadedBase implements IBufPacketReceiver {

    public void networkPackNT(int range) {
        TileEntity tile = (TileEntity) (Object) this;
        World world = tile.getWorld();
        if (world == null || world.isRemote) {
            return;
        }

        BlockPos pos = tile.getPos();
        PacketDispatcherCompat.sendToAllAround(
                new BufPacket(pos.getX(), pos.getY(), pos.getZ(), this),
                new TargetPoint(world.provider.getDimension(), pos.getX(), pos.getY(), pos.getZ(), range)
        );
    }

    @Override
    public void serialize(ByteBuf buf) {
    }

    @Override
    public void deserialize(ByteBuf buf) {
    }
}
