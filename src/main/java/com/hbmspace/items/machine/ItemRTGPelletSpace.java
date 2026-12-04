package com.hbmspace.items.machine;

import com.google.common.collect.ImmutableMap;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemRTGPellet;
import com.hbmspace.items.IDynamicModelsSpace;
import com.hbmspace.items.ModItemsSpace;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.ModelRotation;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;

import java.lang.reflect.Field;
import java.util.Map;

import static com.hbm.items.ItemEnumMulti.ROOT_PATH;

public class ItemRTGPelletSpace extends ItemRTGPellet implements IDynamicModelsSpace {
    String texturePath;
    public ItemRTGPelletSpace(int heatIn, String s) {
        super(heatIn, s);
        texturePath = s;
        ModItems.ALL_ITEMS.remove(this);
        ModItemsSpace.ALL_ITEMS.add(this);
        IDynamicModelsSpace.INSTANCES.add(this);
    }

    public ItemRTGPelletSpace setDecayItem(ItemStack output, long halflife, int halflifes) {
        setField("doesDecay", true);
        setDecayOutput(output);
        setField("halflife", halflife);
        setField("lifespan", halflife * halflifes);
        setField("halflifes", (long) halflifes);
        addLegacyPelletRecipe(output);
        return this;
    }

    private void setDecayOutput(ItemStack output) {
        Field field = getField("decayItem");
        if (field == null) return;

        try {
            if (field.getType() == ItemStack.class) {
                field.set(this, output.copy());
            } else if (field.getType() == Item.class) {
                field.set(this, output.getItem());
            }
        } catch (IllegalAccessException ignored) {
        }
    }

    private void setField(String name, Object value) {
        Field field = getField(name);
        if (field == null) return;

        try {
            field.set(this, value);
        } catch (IllegalAccessException ignored) {
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void addLegacyPelletRecipe(ItemStack output) {
        Field field = getField("pelletMap");
        if (field == null) return;

        try {
            Object value = field.get(null);
            if (value instanceof Map) {
                ((Map) value).put(this, output.copy());
            }
        } catch (IllegalAccessException ignored) {
        }
    }

    private static Field getField(String name) {
        try {
            Field field = ItemRTGPellet.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    @Override
    public void bakeModel(ModelBakeEvent event) {
        try {
            IModel baseModel = ModelLoaderRegistry.getModel(new ResourceLocation("minecraft", "item/generated"));
            ResourceLocation spriteLoc = new ResourceLocation("hbm", ROOT_PATH + texturePath);
            IModel retexturedModel = baseModel.retexture(
                    ImmutableMap.of(
                            "layer0", spriteLoc.toString()
                    )

            );
            IBakedModel bakedModel = retexturedModel.bake(ModelRotation.X0_Y0, DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
            ModelResourceLocation bakedModelLocation = new ModelResourceLocation(spriteLoc, "inventory");
            event.getModelRegistry().putObject(bakedModelLocation, bakedModel);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public void registerModel() {
        ModelLoader.setCustomModelResourceLocation(this, 0, new ModelResourceLocation(new ResourceLocation("hbm", ROOT_PATH + texturePath), "inventory"));
    }

    @Override
    public void registerSprite(TextureMap map) {
        map.registerSprite(new ResourceLocation("hbm", ROOT_PATH + texturePath));
    }
}
