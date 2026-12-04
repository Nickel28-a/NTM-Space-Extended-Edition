package com.hbmspace.items;

import com.google.common.collect.ImmutableMap;
import com.hbm.items.IDynamicModels;
import com.hbm.items.ItemBase;
import com.hbm.items.ModItems;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.ModelRotation;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;

public class ItemBakedSpace extends ItemBase implements IDynamicModelsSpace {

    private static final String ROOT_PATH = "items/";

    private final String texturePath;

    public ItemBakedSpace(String s, String texturePath){
        super(s);
        this.texturePath = texturePath;
        ModItems.ALL_ITEMS.remove(this);
        ModItemsSpace.ALL_ITEMS.add(this);
        com.hbmspace.compat.HbmDynamicModelsCompat.remove(this);
        IDynamicModelsSpace.INSTANCES.add(this);
    }

    public ItemBakedSpace(String s){
        super(s);
        this.texturePath = s;
        ModItems.ALL_ITEMS.remove(this);
        ModItemsSpace.ALL_ITEMS.add(this);
        com.hbmspace.compat.HbmDynamicModelsCompat.remove(this);
        IDynamicModelsSpace.INSTANCES.add(this);
    }

    @Override
    public void bakeModel(ModelBakeEvent event) {
        try {
            IModel baseModel = ModelLoaderRegistry.getModel(new ResourceLocation("minecraft", "item/generated"));
            ResourceLocation spriteLoc = getSpriteLocation();
            IModel retexturedModel = baseModel.retexture(ImmutableMap.of("layer0", spriteLoc.toString()));
            IBakedModel bakedModel = retexturedModel.bake(ModelRotation.X0_Y0, DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
            event.getModelRegistry().putObject(new ModelResourceLocation(spriteLoc, "inventory"), bakedModel);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void registerModel() {
        ModelLoader.setCustomModelResourceLocation(this, 0, new ModelResourceLocation(getSpriteLocation(), "inventory"));
    }

    @Override
    public void registerSprite(TextureMap map) {
        map.registerSprite(getSpriteLocation());
    }

    private ResourceLocation getSpriteLocation() {
        return new ResourceLocation("hbm", ROOT_PATH + texturePath);
    }
}
