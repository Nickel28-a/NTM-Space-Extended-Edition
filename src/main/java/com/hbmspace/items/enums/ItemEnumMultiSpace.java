package com.hbmspace.items.enums;

import com.google.common.collect.ImmutableMap;
import com.hbm.items.ItemBase;
import com.hbm.items.ModItems;
import com.hbmspace.items.IDynamicModelsSpace;
import com.hbmspace.items.ModItemsSpace;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.ModelRotation;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;

import java.util.Locale;

public class ItemEnumMultiSpace<E extends Enum<E>> extends ItemBase implements IDynamicModelsSpace {

    private static final String ROOT_PATH = "items/";

    protected final String[] textures;
    protected final E[] theEnum;
    protected final boolean multiName;
    protected final boolean multiTexture;

    public ItemEnumMultiSpace(String registryName, E[] theEnum, boolean multiName, boolean multiTexture) {
        super(registryName);
        this.setHasSubtypes(true);
        this.theEnum = theEnum;
        this.multiName = multiName;
        this.multiTexture = multiTexture;
        this.textures = buildTextures(registryName, theEnum);
        ModItems.ALL_ITEMS.remove(this);
        ModItemsSpace.ALL_ITEMS.add(this);
        com.hbmspace.compat.HbmDynamicModelsCompat.remove(this);
        IDynamicModelsSpace.INSTANCES.add(this);
    }

    public ItemEnumMultiSpace(String registryName, E[] theEnum, boolean multiName, String texture) {
        super(registryName);
        this.setHasSubtypes(true);
        this.theEnum = theEnum;
        this.multiName = multiName;
        this.multiTexture = false;
        this.textures = new String[] { texture };
        ModItems.ALL_ITEMS.remove(this);
        ModItemsSpace.ALL_ITEMS.add(this);
        com.hbmspace.compat.HbmDynamicModelsCompat.remove(this);
        IDynamicModelsSpace.INSTANCES.add(this);
    }

    @Override
    public void registerSprite(TextureMap map) {
        for (String texture : textures) {
            map.registerSprite(getSpriteLocation(texture));
        }
    }

    @Override
    public void registerModel() {
        for (int i = 0; i < theEnum.length; i++) {
            ModelLoader.setCustomModelResourceLocation(this, i, getModelLocation(i));
        }
    }

    @Override
    public void bakeModel(ModelBakeEvent event) {
        try {
            IModel baseModel = ModelLoaderRegistry.getModel(new ResourceLocation("minecraft", "item/generated"));
            for (int i = 0; i < theEnum.length; i++) {
                ResourceLocation spriteLoc = getSpriteLocation(textureForMeta(i));
                IModel retexturedModel = baseModel.retexture(ImmutableMap.of("layer0", spriteLoc.toString()));
                IBakedModel bakedModel = retexturedModel.bake(ModelRotation.X0_Y0, DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
                event.getModelRegistry().putObject(getModelLocation(i), bakedModel);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
        if (!this.isInCreativeTab(tab)) return;

        for (int i = 0; i < theEnum.length; i++) {
            items.add(new ItemStack(this, 1, i));
        }
    }

    public ItemStack stackFromEnum(int amount, E entry) {
        return new ItemStack(this, amount, entry.ordinal());
    }

    public ItemStack stackFromEnum(E entry) {
        return stackFromEnum(1, entry);
    }

    public boolean isMultiTexture() {
        return multiTexture;
    }

    @Override
    public ItemEnumMultiSpace<E> setTranslationKey(String key) {
        super.setTranslationKey(key);
        return this;
    }

    @Override
    public String getTranslationKey(ItemStack stack) {
        if (!multiName) {
            return super.getTranslationKey(stack);
        }

        E entry = theEnum[Math.floorMod(stack.getItemDamage(), theEnum.length)];
        return super.getTranslationKey() + getSeparationChar() + entry.name().toLowerCase(Locale.US);
    }

    @Override
    public ItemEnumMultiSpace<E> setCreativeTab(CreativeTabs tab) {
        super.setCreativeTab(tab);
        return this;
    }

    protected String getSeparationChar() {
        return ".";
    }

    private static <E extends Enum<E>> String[] buildTextures(String registryName, E[] theEnum) {
        String[] result = new String[theEnum.length];
        for (int i = 0; i < theEnum.length; i++) {
            result[i] = registryName + "." + theEnum[i].name().toLowerCase(Locale.US);
        }
        return result;
    }

    private String textureForMeta(int meta) {
        if (multiTexture) {
            return textures[Math.floorMod(meta, textures.length)];
        }
        return textures[0];
    }

    private ModelResourceLocation getModelLocation(int meta) {
        return new ModelResourceLocation(getSpriteLocation(textureForMeta(meta)), "inventory");
    }

    private ResourceLocation getSpriteLocation(String texture) {
        return new ResourceLocation("hbm", ROOT_PATH + texture);
    }
}
