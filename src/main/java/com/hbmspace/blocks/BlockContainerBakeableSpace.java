package com.hbmspace.blocks;

import com.hbm.blocks.ModBlocks;
import com.google.common.collect.ImmutableMap;
import com.hbm.render.block.BlockBakeFrame;
import com.hbmspace.items.IDynamicModelsSpace;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.ModelRotation;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.Item;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;

import java.util.Objects;

public abstract class BlockContainerBakeableSpace extends BlockContainer implements IDynamicModelsSpace {
    protected BlockBakeFrame blockFrame;

    public BlockContainerBakeableSpace(Material m, String s, BlockBakeFrame frame) {
        super(m);
        this.setTranslationKey(s);
        this.setRegistryName(s);
        this.setHarvestLevel("pickaxe", 0);
        this.blockFrame = frame;
        ModBlocks.ALL_BLOCKS.remove(this);
        ModBlocksSpace.ALL_BLOCKS.add(this);
        com.hbmspace.compat.HbmDynamicModelsCompat.remove(this);
        IDynamicModelsSpace.INSTANCES.add(this);
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @Override
    public void bakeModel(ModelBakeEvent event) {
        try {
            IModel baseModel = ModelLoaderRegistry.getModel(blockFrame.getBaseModelLocation());
            ImmutableMap.Builder<String, String> textureMap = ImmutableMap.builder();
            blockFrame.putTextures(textureMap);
            IModel retexturedModel = baseModel.retexture(textureMap.build());
            IBakedModel[] bakedModels = new IBakedModel[4];

            for(int i = 0; i < EnumFacing.HORIZONTALS.length; i++) {
                EnumFacing facing = EnumFacing.HORIZONTALS[i];
                bakedModels[i] = retexturedModel.bake(
                        ModelRotation.getModelRotation(0, BlockBakeFrame.getYRotationForFacing(facing)),
                        DefaultVertexFormats.BLOCK,
                        ModelLoader.defaultTextureGetter()
                );
            }

            ModelResourceLocation inventoryLocation = new ModelResourceLocation(
                    Objects.requireNonNull(getRegistryName()),
                    "inventory"
            );
            event.getModelRegistry().putObject(inventoryLocation, bakedModels[2]);
            event.getModelRegistry().putObject(
                    new ModelResourceLocation(Objects.requireNonNull(getRegistryName()), "normal"),
                    bakedModels[2]
            );

            for(int i = 0; i < bakedModels.length; i++) {
                ModelResourceLocation worldLocation = new ModelResourceLocation(
                        Objects.requireNonNull(getRegistryName()),
                        "facing=" + EnumFacing.HORIZONTALS[i].getName()
                );
                event.getModelRegistry().putObject(worldLocation, bakedModels[i]);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void registerModel() {
        ModelLoader.setCustomModelResourceLocation(
                Item.getItemFromBlock(this),
                0,
                new ModelResourceLocation(Objects.requireNonNull(this.getRegistryName()), "inventory")
        );
    }

    @Override
    public void registerSprite(TextureMap map) {
        blockFrame.registerBlockTextures(map);
    }
}
