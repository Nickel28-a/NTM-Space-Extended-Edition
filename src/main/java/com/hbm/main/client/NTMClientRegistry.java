package com.hbm.main.client;

import com.hbm.render.tileentity.IItemRendererProvider;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.Item;
import net.minecraft.util.registry.IRegistry;

import java.lang.reflect.Method;

/**
 * Legacy CE client registry bridge for NTM-Extended 3.x.
 */
public class NTMClientRegistry {

    public static TextureAtlasSprite contrail;
    public static TextureAtlasSprite particle_base;
    public static TextureAtlasSprite fog;
    public static TextureAtlasSprite debugPower;
    public static TextureAtlasSprite debugFluid;
    public static boolean ctmWarning;

    public static void bindTeisr(Item item, TileEntityItemStackRenderer renderer) {
        if(item != null && renderer != null) {
            item.setTileEntityItemStackRenderer(renderer);
        }
    }

    public static void bindTeisrs(Iterable<IItemRendererProvider> providers) {
        if(providers == null) {
            return;
        }
        for(IItemRendererProvider provider : providers) {
            for(Item item : provider.getItemsForRenderer()) {
                bindTeisr(item, provider.getRenderer(item));
            }
        }
    }

    public static void unbindTeisr(Item item) {
        if(item != null) {
            item.setTileEntityItemStackRenderer(TileEntityItemStackRenderer.instance);
        }
    }

    public static void unbindTeisrs(Item... items) {
        if(items == null) {
            return;
        }
        for(Item item : items) {
            unbindTeisr(item);
        }
    }

    public static ModelResourceLocation getSyntheticTeisrModelLocation(Item item) {
        return new ModelResourceLocation(item.getRegistryName(), "inventory");
    }

    public static void wrapAllTeisrModels(IRegistry<ModelResourceLocation, IBakedModel> registry) {
        if(registry == null) {
            return;
        }
        for(Item item : Item.REGISTRY) {
            wrapTeisrModel(item, registry);
        }
    }

    public static void wrapTeisrModel(Item item, IRegistry<ModelResourceLocation, IBakedModel> registry) {
        if(registry == null || item == null || item.getTileEntityItemStackRenderer() == TileEntityItemStackRenderer.instance) {
            return;
        }
        Method swapModels;
        try {
            swapModels = Class.forName("com.hbm.main.ModEventHandlerClient")
                    .getMethod("swapModels", Item.class, IRegistry.class);
        } catch (ReflectiveOperationException ex) {
            return;
        }
        try {
            swapModels.invoke(null, item, registry);
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
