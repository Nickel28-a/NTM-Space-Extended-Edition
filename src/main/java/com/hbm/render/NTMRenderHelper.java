package com.hbm.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

public class NTMRenderHelper {

    public static void bindTexture(ResourceLocation texture) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
    }

    public static void bindBlockTexture() {
        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
    }
}
