package com.hbmspace.inventory.gui;

import com.hbmspace.lib.PacketDispatcherCompat;
import com.hbmspace.inventory.slots.SlotLayer;
import com.hbmspace.packet.toserver.GuiLayerPacket;
import net.minecraft.inventory.Container;

public abstract class GuiInfoContainerLayered extends GuiInfoContainerSpace {

    protected int currentLayer = 0;

    public GuiInfoContainerLayered(Container container) {
        super(container);
    }

    public void setLayer(int layer) {
        currentLayer = layer;
        for(Object o : inventorySlots.inventorySlots) {
            if(!(o instanceof SlotLayer slot)) continue;
            slot.setLayer(layer);
        }

        PacketDispatcherCompat.sendToServer(new GuiLayerPacket(layer));
    }

    public int getLayer() {
        return currentLayer;
    }

}
