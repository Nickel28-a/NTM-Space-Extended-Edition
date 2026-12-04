package com.hbmspace.lib;

import com.hbm.config.VersatileConfig;
import com.hbm.inventory.OreDictManager;
import com.hbm.saveddata.satellites.Satellite;
import com.hbm.saveddata.satellites.SatelliteSavedData;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.Random;

public final class HbmCompat {

    private static boolean legacyFluidsChecked;

    private static final boolean OLD_FLOWER_SYSTEM_AVAILABLE = classResourceExists("com.hbm.blocks.PlantEnums")
            && classResourceExists("com.hbm.blocks.generic.BlockNTMFlower")
            && classResourceExists("com.hbm.world.feature.NTMFlowers")
            && classResourceExists("com.hbm.world.phased.PhasedStructureRegistry")
            && hasModBlocksField("plant_flower");

    private HbmCompat() {
    }

    public static boolean hasOldFlowerSystem() {
        return OLD_FLOWER_SYSTEM_AVAILABLE;
    }

    public static boolean isModernNtmExtended() {
        return classResourceExists("com.hbm.packet.PlayerInformPacket")
                || (classResourceExists("com.hbm.blocks.network.BlockFluidPipeMk2")
                && !classResourceExists("com.hbm.packet.toclient.PlayerInformPacketLegacy"));
    }

    public static boolean canLoadClass(String name) {
        return classResourceExists(name);
    }

    public static boolean hasLegacyRecipeTweakerApi() {
        return !isModernNtmExtended()
                && classResourceExists("com.hbm.api.recipe.IRecipeRegisterListener")
                && classResourceExists("com.hbm.inventory.recipes.loader.SerializableRecipe");
    }

    public static void ensureLegacyFluids() {
        if (legacyFluidsChecked) {
            return;
        }

        legacyFluidsChecked = true;

        try {
            Class<?> fluids = Class.forName("com.hbm.inventory.fluid.Fluids", false, HbmCompat.class.getClassLoader());
            Field oxygen = fluids.getField("OXYGEN");
            if (oxygen.get(null) == null) {
                Method init = fluids.getMethod("init");
                init.invoke(null);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isRtgDecayEnabled() {
        try {
            Method method = VersatileConfig.class.getMethod("rtgDecay");
            Object result = method.invoke(null);
            return result instanceof Boolean && (Boolean) result;
        } catch (Throwable ignored) {
            return VersatileConfig.getShortDecayChance() > 0 || VersatileConfig.getLongDecayChance() > 0;
        }
    }

    public static boolean isSkyboxEnabled() {
        Boolean enabled = generalConfigBoolean("enableSkyboxes");
        if (enabled != null) {
            return enabled;
        }

        enabled = generalConfigBoolean("enableSkybox");
        return enabled == null || enabled;
    }

    public static boolean isRadonEnabled() {
        Boolean enabled = generalConfigBoolean("enableRadon");
        if (enabled != null) {
            return enabled;
        }

        enabled = generalConfigBoolean("enableRad");
        if (enabled != null) {
            return enabled;
        }

        enabled = generalConfigBoolean("enableRads");
        return enabled == null || enabled;
    }

    public static boolean isAsbestosDustEnabled() {
        Boolean enabled = generalConfigBoolean("enableAsbestosDust");
        if (enabled != null) {
            return enabled;
        }

        enabled = generalConfigBoolean("enableAsbestos");
        return enabled == null || enabled;
    }

    public static boolean isLbsmSimpleCraftingEnabled() {
        Boolean lbsm = generalConfigBoolean("enableLBSM");
        Boolean simple = generalConfigBoolean("enableLBSMSimpleCrafting");
        return Boolean.TRUE.equals(lbsm) && Boolean.TRUE.equals(simple);
    }

    public static boolean isThreadedAtmospheresEnabled() {
        Boolean enabled = generalConfigBoolean("enableThreadedAtmospheres");
        return enabled != null && enabled;
    }

    public static boolean is528Enabled() {
        Boolean enabled = generalConfigBoolean("enable528");
        return enabled != null && enabled;
    }

    public static IBlockState basaltOreState(int meta) {
        Block oldBasaltOre = modBlock("basalt_ore");
        if (oldBasaltOre != null) {
            return oldBasaltOre.getStateFromMeta(meta);
        }

        String fieldName;
        switch (meta) {
            case 0:
                fieldName = "basalt_sulfur";
                break;
            case 1:
                fieldName = "basalt_fluorite";
                break;
            case 2:
                fieldName = "basalt_asbestos";
                break;
            case 3:
            case 4:
                fieldName = "basalt_gem";
                break;
            default:
                return null;
        }

        Block block = modBlock(fieldName);
        return block == null ? null : block.getDefaultState();
    }

    public static IBlockState deadPlantState(Random random, int meta) {
        Block oldPlantDead = modBlock("plant_dead");
        if (oldPlantDead != null) {
            return oldPlantDead.getStateFromMeta(meta);
        }

        String[] splitPlants = {
                "plant_dead_generic",
                "plant_dead_grass",
                "plant_dead_flower",
                "plant_dead_big_flower",
                "plant_dead_fern"
        };
        int index = random != null ? random.nextInt(splitPlants.length) : Math.floorMod(meta, splitPlants.length);
        Block block = modBlock(splitPlants[index]);
        return block == null ? null : block.getDefaultState();
    }

    public static String wireFine(OreDictManager.DictFrame frame) {
        String wire = invokeDictFrameString(frame, "wireFine");
        if (wire != null) {
            return wire;
        }

        wire = invokeDictFrameString(frame, "wire");
        return wire != null ? wire : frame.any();
    }

    public static String[] allNuggets(OreDictManager.DictFrame frame) {
        String[] nuggets = invokeDictFrameStringArray(frame, "allNuggets");
        if (nuggets != null) {
            return nuggets;
        }

        nuggets = invokeDictFrameAll(frame, "NUGGET");
        if (nuggets != null) {
            return nuggets;
        }

        String nugget = invokeDictFrameString(frame, "nugget");
        return new String[]{nugget != null ? nugget : frame.any()};
    }

    public static ItemStack modItemStack(String fieldName, String fallbackFieldName) {
        ItemStack stack = modItemStack(fieldName);
        return stack.isEmpty() ? modItemStack(fallbackFieldName) : stack;
    }

    public static ItemStack modItemStack(String fieldName) {
        Item item = modItem(fieldName);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    public static Item modItem(String fieldName) {
        try {
            Class<?> modItems = Class.forName("com.hbm.items.ModItems", false, HbmCompat.class.getClassLoader());
            Field field = modItems.getField(fieldName);
            Object value = field.get(null);
            if (value instanceof Item) {
                return (Item) value;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static Item modItem(String fieldName, String fallbackFieldName) {
        Item item = modItem(fieldName);
        return item == null ? modItem(fallbackFieldName) : item;
    }

    public static Block modBlock(String fieldName) {
        try {
            Class<?> modBlocks = Class.forName("com.hbm.blocks.ModBlocks", false, HbmCompat.class.getClassLoader());
            Field field = modBlocks.getField(fieldName);
            Object value = field.get(null);
            if (value instanceof Block) {
                return (Block) value;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static Block modBlock(String fieldName, String fallbackFieldName) {
        Block block = modBlock(fieldName);
        return block == null ? modBlock(fallbackFieldName) : block;
    }

    public static ItemStack modBlockStack(String fieldName) {
        Block block = modBlock(fieldName);
        return block == null ? ItemStack.EMPTY : new ItemStack(block);
    }

    public static ItemStack modBlockStack(String fieldName, String fallbackFieldName) {
        Block block = modBlock(fieldName, fallbackFieldName);
        return block == null ? ItemStack.EMPTY : new ItemStack(block);
    }

    @SuppressWarnings("unchecked")
    public static Map<Integer, Satellite> clientSatellites(World world) {
        try {
            Method method = SatelliteSavedData.class.getMethod("getClientSats");
            Object result = method.invoke(null);
            if (result instanceof Map) {
                return (Map<Integer, Satellite>) result;
            }
        } catch (Throwable ignored) {
        }

        if (world != null) {
            try {
                SatelliteSavedData data = SatelliteSavedData.getData(world);
                if (data != null && data.sats != null) {
                    return data.sats;
                }
            } catch (Throwable ignored) {
            }
        }

        return Collections.emptyMap();
    }

    public static float impactDust(World world) {
        return invokeImpactWorldHandlerFloat("getDustForClient", world);
    }

    public static float impactFire(World world) {
        return invokeImpactWorldHandlerFloat("getFireForClient", world);
    }

    public static double getDigamma(EntityLivingBase entity) {
        try {
            Class<?> livingProps = Class.forName("com.hbm.capability.HbmLivingProps", false, HbmCompat.class.getClassLoader());
            Method method = livingProps.getMethod("getDigamma", EntityLivingBase.class);
            Object result = method.invoke(null, entity);
            return result instanceof Number ? ((Number) result).doubleValue() : 0.0D;
        } catch (Throwable ignored) {
            return 0.0D;
        }
    }

    public static void setDigamma(EntityLivingBase entity, double digamma) {
        try {
            Class<?> livingProps = Class.forName("com.hbm.capability.HbmLivingProps", false, HbmCompat.class.getClassLoader());
            try {
                Method method = livingProps.getMethod("setDigamma", EntityLivingBase.class, float.class);
                method.invoke(null, entity, (float) digamma);
                return;
            } catch (NoSuchMethodException ignored) {
            }

            Method method = livingProps.getMethod("setDigamma", EntityLivingBase.class, double.class);
            method.invoke(null, entity, digamma);
        } catch (Throwable ignored) {
        }
    }

    private static float invokeImpactWorldHandlerFloat(String methodName, World world) {
        try {
            Class<?> impactWorldHandler = Class.forName("com.hbm.handler.ImpactWorldHandler", false, HbmCompat.class.getClassLoader());
            Method method = impactWorldHandler.getMethod(methodName, World.class);
            Object result = method.invoke(null, world);
            return result instanceof Number ? ((Number) result).floatValue() : 0.0F;
        } catch (Throwable ignored) {
            return 0.0F;
        }
    }

    private static boolean classResourceExists(String name) {
        String resource = name.replace('.', '/') + ".class";
        ClassLoader loader = HbmCompat.class.getClassLoader();
        if (loader != null && loader.getResource(resource) != null) {
            return true;
        }

        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        return contextLoader != null && contextLoader != loader && contextLoader.getResource(resource) != null;
    }

    private static boolean hasModBlocksField(String name) {
        try {
            if (!classResourceExists("com.hbm.blocks.ModBlocks")) {
                return false;
            }
            Class<?> modBlocks = Class.forName("com.hbm.blocks.ModBlocks", false, HbmCompat.class.getClassLoader());
            Field field = modBlocks.getField(name);
            return field != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Boolean generalConfigBoolean(String fieldName) {
        try {
            Class<?> generalConfig = Class.forName("com.hbm.config.GeneralConfig", false, HbmCompat.class.getClassLoader());
            Field field = generalConfig.getField(fieldName);
            Object value = field.get(null);
            return value instanceof Boolean ? (Boolean) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String invokeDictFrameString(OreDictManager.DictFrame frame, String methodName) {
        try {
            Method method = frame.getClass().getMethod(methodName);
            Object value = method.invoke(frame);
            return value instanceof String ? (String) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String[] invokeDictFrameStringArray(OreDictManager.DictFrame frame, String methodName) {
        try {
            Method method = frame.getClass().getMethod(methodName);
            Object value = method.invoke(frame);
            return value instanceof String[] ? (String[]) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String[] invokeDictFrameAll(OreDictManager.DictFrame frame, String shapeName) {
        try {
            Class<?> shapes = Class.forName("com.hbm.inventory.material.MaterialShapes", false, HbmCompat.class.getClassLoader());
            Object shape = Enum.valueOf((Class<? extends Enum>) shapes.asSubclass(Enum.class), shapeName);
            Method method = frame.getClass().getMethod("all", shapes);
            Object value = method.invoke(frame, shape);
            return value instanceof String[] ? (String[]) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
