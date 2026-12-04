package com.hbmspace.blocks;

import com.google.common.collect.ImmutableMap;
import com.hbm.blocks.ICustomBlockItem;
import com.hbm.main.MainRegistry;
import com.hbm.render.block.BlockBakeFrame;
import com.hbmspace.items.IDynamicModelsSpace;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.model.ModelRotation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class BlockEnumMetaSpace<E extends Enum<E>> extends Block implements ICustomBlockItem, IDynamicModelsSpace {

    public static final PropertyInteger META = PropertyInteger.create("meta", 0, 15);

    protected short META_COUNT;
    protected boolean separateTranslationKeys = true;
    protected BlockBakeFrame[] blockFrames;
    protected boolean showMetaInCreative = true;
    protected boolean multiTexture;

    public final boolean multiName;
    public E[] blockEnum;

    public BlockEnumMetaSpace(Material mat, SoundType type, String registryName, E[] blockEnum, boolean multiName, boolean multiTexture) {
        super(mat);
        this.setTranslationKey(registryName);
        this.setRegistryName(registryName);
        this.setSoundType(type);
        this.setHarvestLevel("pickaxe", 0);
        this.setCreativeTab(MainRegistry.controlTab);
        this.META_COUNT = (short) Math.min(16, Math.max(1, blockEnum.length));
        this.blockEnum = blockEnum;
        this.multiName = multiName;
        this.multiTexture = multiTexture;
        this.blockFrames = generateBlockFrames(registryName);
        this.setDefaultState(this.blockState.getBaseState().withProperty(META, 0));
        ModBlocksSpace.ALL_BLOCKS.add(this);
        IDynamicModelsSpace.INSTANCES.add(this);
    }

    public static <E extends Enum<E>> IBlockState stateFromEnum(Block block, E value) {
        return block.getDefaultState().withProperty(META, value.ordinal());
    }

    protected BlockBakeFrame[] generateBlockFrames(String registryName) {
        BlockBakeFrame[] frames = new BlockBakeFrame[Math.max(1, this.blockEnum.length)];
        for (int i = 0; i < frames.length; i++) {
            String enumName = this.blockEnum[i].name().toLowerCase(Locale.US);
            String texture = this.multiTexture ? registryName + "." + enumName : registryName;
            frames[i] = BlockBakeFrame.cubeAll(texture);
        }
        return frames;
    }

    public String enumToTranslationKey(Enum<?> value) {
        return this.getTranslationKey() + "." + value.name().toLowerCase(Locale.US);
    }

    public E getEnumFromState(IBlockState state) {
        int index = rectify(getMetaFromState(state)) % this.blockEnum.length;
        return this.blockEnum[index];
    }

    public IBlockState getRandomState(Random random) {
        return this.getDefaultState().withProperty(META, random.nextInt(Math.max(1, this.META_COUNT)));
    }

    protected int rectify(int meta) {
        if (this.META_COUNT <= 0) {
            return 0;
        }
        return Math.floorMod(meta, this.META_COUNT);
    }

    protected boolean useSpecialRenderer() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerModel() {
        Item item = Item.getItemFromBlock(this);
        if (item == Items.AIR) {
            return;
        }
        String variant = useSpecialRenderer() ? "inventory" : "meta=%d";
        for (int i = 0; i < this.META_COUNT; i++) {
            ModelLoader.setCustomModelResourceLocation(item, i,
                    new ModelResourceLocation(this.getRegistryName(), useSpecialRenderer() ? variant : String.format(variant, i)));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerSprite(TextureMap map) {
        if (useSpecialRenderer() || this.blockFrames == null) {
            return;
        }
        for (BlockBakeFrame frame : this.blockFrames) {
            if (frame != null) {
                frame.registerBlockTextures(map);
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void bakeModel(ModelBakeEvent event) {
        if (useSpecialRenderer() || this.blockFrames == null || this.blockFrames.length == 0) {
            return;
        }
        for (int i = 0; i < this.META_COUNT; i++) {
            try {
                BlockBakeFrame frame = this.blockFrames[i % this.blockFrames.length];
                IModel baseModel = ModelLoaderRegistry.getModel(frame.getBaseModelLocation());
                ImmutableMap.Builder<String, String> textureMap = ImmutableMap.builder();
                frame.putTextures(textureMap);
                IBakedModel baked = baseModel.retexture(textureMap.build()).bake(
                        ModelRotation.X0_Y0,
                        DefaultVertexFormats.BLOCK,
                        ModelLoader.defaultTextureGetter()
                );
                event.getModelRegistry().putObject(new ModelResourceLocation(this.getRegistryName(), "meta=" + i), baked);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    protected boolean getShowMetaInCreative() {
        return this.showMetaInCreative;
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        drops.addAll(getDrops(world, pos, state, fortune));
    }

    @Override
    public @NotNull List<ItemStack> getDrops(IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        return Collections.singletonList(new ItemStack(Item.getItemFromBlock(this), 1, getMetaFromState(state)));
    }

    @Override
    public void registerItem() {
        EnumMetaBlockItem itemBlock = new EnumMetaBlockItem(this);
        itemBlock.setRegistryName(this.getRegistryName());
        if (this.showMetaInCreative) {
            itemBlock.setCreativeTab(this.getCreativeTab());
        }
        ForgeRegistries.ITEMS.register(itemBlock);
    }

    @Override
    public @NotNull IBlockState getStateForPlacement(@NotNull World worldIn, @NotNull BlockPos pos, @NotNull EnumFacing facing,
                                                     float hitX, float hitY, float hitZ, int meta,
                                                     @NotNull EntityLivingBase placer, @NotNull EnumHand hand) {
        return this.getDefaultState().withProperty(META, rectify(meta));
    }

    @Override
    public @NotNull ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
        return new ItemStack(Item.getItemFromBlock(this), 1, getMetaFromState(state));
    }

    @Override
    protected @NotNull BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, META);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(META);
    }

    @Override
    public @NotNull IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(META, rectify(meta));
    }

    @Override
    public int damageDropped(@NotNull IBlockState state) {
        return getMetaFromState(state);
    }

    @Override
    public void getSubBlocks(CreativeTabs itemIn, NonNullList<ItemStack> items) {
        if (this.showMetaInCreative && (itemIn == CreativeTabs.SEARCH || itemIn == this.getCreativeTab())) {
            for (int i = 0; i < this.META_COUNT; i++) {
                items.add(new ItemStack(this, 1, i));
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public StateMapperBase getStateMapper(ResourceLocation loc) {
        if (useSpecialRenderer()) {
            return new StateMapperBase() {
                @Override
                protected @NotNull ModelResourceLocation getModelResourceLocation(@NotNull IBlockState state) {
                    return new ModelResourceLocation(loc, "normal");
                }
            };
        }
        return new StateMapperBase() {
            @Override
            protected @NotNull ModelResourceLocation getModelResourceLocation(@NotNull IBlockState state) {
                return new ModelResourceLocation(loc, "meta=" + state.getValue(META));
            }
        };
    }

    @Override
    public Object getSelf() {
        return this;
    }

    public static class EnumMetaBlockItem extends ItemBlock {

        protected final BlockEnumMetaSpace<?> metaBlock;

        public EnumMetaBlockItem(Block block) {
            super(block);
            this.metaBlock = (BlockEnumMetaSpace<?>) block;
            this.setHasSubtypes(true);
            this.setMaxDamage(0);
        }

        @Override
        public int getMetadata(int damage) {
            return damage;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void getSubItems(CreativeTabs tab, NonNullList<ItemStack> items) {
            if (this.isInCreativeTab(tab)) {
                for (int i = 0; i < this.metaBlock.META_COUNT; i++) {
                    items.add(new ItemStack(this, 1, i));
                }
            }
        }

        @Override
        public @NotNull String getTranslationKey(ItemStack stack) {
            if (this.metaBlock.multiName && this.metaBlock.blockEnum.length > 0) {
                int index = Math.floorMod(stack.getMetadata(), this.metaBlock.blockEnum.length);
                return this.metaBlock.enumToTranslationKey(this.metaBlock.blockEnum[index]);
            }
            return this.block.getTranslationKey();
        }
    }
}
