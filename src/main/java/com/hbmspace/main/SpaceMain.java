package com.hbmspace.main;

import com.hbm.entity.logic.IChunkLoader;
import com.hbm.handler.GuiHandler;
import com.hbm.inventory.recipes.loader.SerializableRecipe;
import com.hbmspace.Tags;
import com.hbmspace.blocks.BlockEnumsSpace;
import com.hbmspace.blocks.ModBlocksSpace;
import com.hbmspace.blocks.fluid.ModFluidsSpace;
import com.hbmspace.capability.HbmLivingCapabilitySpace;
import com.hbmspace.commands.CommandStations;
import com.hbmspace.commands.CommandTotalTime;
import com.hbmspace.config.SpaceConfig;
import com.hbmspace.config.WorldConfigSpace;
import com.hbmspace.commands.CommandSpaceTP;
import com.hbmspace.dim.SolarSystem;
import com.hbmspace.dim.WorldTypeTeleport;
import com.hbmspace.enums.EnumAddonTypes;
import com.hbmspace.handler.RocketStruct;
import com.hbmspace.handler.registires.ModBlocksReplaceHandler;
import com.hbmspace.handler.registires.ModItemsReplaceHandler;
import com.hbmspace.inventory.OreDictManagerSpace;
import com.hbmspace.items.ModItemsSpace;
import com.hbmspace.items.weapon.ItemCustomMissilePart;
import com.hbmspace.lib.HBMSpaceSoundHandler;
import com.hbmspace.lib.HbmCompat;
import com.hbmspace.packet.PacketRegistry;
import com.hbmspace.potion.HbmPotion;
import com.hbmspace.render.misc.RocketPart;
import com.hbmspace.tileentity.machine.TileEntityMachinePumpBaseTweaks;
import com.hbmspace.world.PlanetGen;
import com.hbmspace.world.feature.OreLayer3DSpace;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.versioning.ArtifactVersion;
import net.minecraftforge.fml.common.versioning.DefaultArtifactVersion;
import net.minecraftforge.fml.common.versioning.VersionRange;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Okay, so if you read this
 * It's mostly separated NTM:Space content from NTM:CE, which I did put on a separate repo. Hopefully that won't take TOO much time.
 * I will try to mostly repeat the structure as it's just comfortable for me
 *
 * "It's fun, after all these times when you've killed me, and now.. all I have to do is to kill you **once**"
 *
 * @author Th3_Sl1ze
*/
@Mod(modid = Tags.MODID, version = Tags.VERSION, name = Tags.MODNAME, acceptedMinecraftVersions = "[1.12.2]", dependencies = "required-after:hbm;required-after:mixinbooter@[10.6,)")
@Mod.EventBusSubscriber
public class SpaceMain {

    @SidedProxy(clientSide = "com.hbmspace.main.ClientProxy", serverSide = "com.hbmspace.main.ServerProxy")
    public static ServerProxy proxy;
    @Mod.Instance(Tags.MODID)
    public static SpaceMain instance;
    public static Logger logger;

    private static final Pattern VERSION_NUMBER_PATTERN = Pattern.compile("(\\d+(?:\\.\\d+){1,3})");

    static {
        HBMSpaceSoundHandler.init();
    }

    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        ModItemsSpace.swapStackSizes(event);
        ModItemsReplaceHandler.initReplacings(event);
    }

    @SubscribeEvent
    public static void onBlockRegister(RegistryEvent.Register<Block> event) {
        ModBlocksReplaceHandler.initReplacings(event);
    }

    public static CreativeTabSpace tabSpace;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        tabSpace = new CreativeTabSpace();
        if (logger == null)
            logger = event.getModLog();


        reloadConfig();

        CapabilityManager.INSTANCE.register(HbmLivingCapabilitySpace.IEntityHbmProps.class, new HbmLivingCapabilitySpace.EntityHbmPropsStorage(), HbmLivingCapabilitySpace.EntityHbmProps.FACTORY);

        OreDictManagerSpace.registerGroups();
        registerLegacyAnvilRecipeTweaker();
        ModFluidsSpace.init();
        com.hbmspace.inventory.fluid.Fluids.init();
        SolarSystem.init();
        HbmPotion.init();
        EnumAddonTypes.init();
        ModItemsSpace.preInit();
        ModBlocksSpace.preInit();
        HbmCompat.ensureLegacyFluids();
        SerializableRecipe.initialize();
        TileEntityMachinePumpBaseTweaks.addSpaceBlocks();

        proxy.registerRenderInfo();
        proxy.preInit(event);

        AutoRegistrySpace.registerTileEntities();
        AutoRegistrySpace.loadAuxiliaryData();
        NetworkRegistry.INSTANCE.registerGuiHandler(instance, new GuiHandler());

        OreDictManagerSpace.registerOres();

        int i = 0;
        AutoRegistrySpace.registerEntities(i);
        ItemCustomMissilePart.initSpaceThrusters();
        PacketRegistry.preInit();

        ForgeChunkManager.setForcedChunkLoadingCallback(this, (tickets, world) -> {
            for(ForgeChunkManager.Ticket ticket : tickets) {
                if(ticket.getType() == ForgeChunkManager.Type.NORMAL) {
                    ChunkLoaderManager.loadTicket(world, ticket);
                    return;
                }

                if(ticket.getEntity() instanceof IChunkLoader) {
                    ((IChunkLoader) ticket.getEntity()).init(ticket);
                }
            }
        });
    }


    public static void reloadConfig() {
        Configuration config = new Configuration(new File(proxy.getDataDir().getPath() + "/config/hbm/hbm_space.cfg"));
        config.load();
        WorldConfigSpace.loadFromConfig(config);
        SpaceConfig.loadFromConfig(config);
        config.save();
    }
    @EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
        initLegacyRecipeTweakers();
        assignCreativeTab();
    }
    /**
     * The CE recipe framework (and with it RecipeTweakerManager) is gone in Extended, so the
     * assembler recipes - which is how every rocket part is made - are pushed into the Extended
     * registry directly. Runs after hbm's own init, which is when base recipes are loaded.
     */
    private static void registerAssemblyRecipes() {
        try {
            com.hbmspace.inventory.recipes.tweakers.AssemblyRecipesTweaker.init();

            int total = -1;
            try {
                Class<?> assembler = Class.forName("com.hbm.inventory.AssemblerRecipes");
                Object recipes = assembler.getField("recipes").get(null);
                if(recipes instanceof java.util.Map<?, ?> map) total = map.size();
            } catch(Throwable ignored) {
            }

            logger.info("[hbmspace] assembler recipes registered, total in registry: {}", total);
        } catch(Throwable t) {
            logger.error("[hbmspace] assembler recipe registration failed", t);
        }
    }

    /** Anvil construction recipes (plates, deco, machines). */
    private static void registerAnvilRecipes() {
        try {
            com.hbmspace.inventory.recipes.tweakers.AnvilRecipeTweaker.init();
            com.hbmspace.compat.recipes.SpaceAnvilRecipes.commit();
            logger.info("[hbmspace] anvil recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] anvil recipe registration failed", t);
        }
    }
    /** Cyclotron: Extended only supports five particle types, see SpaceCyclotron. */
    private static void registerCyclotronRecipes() {
        try {
            com.hbmspace.inventory.recipes.tweakers.CyclotronRecipesTweaker.init();
            logger.info("[hbmspace] cyclotron recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] cyclotron registration failed", t);
        }
    }
    /** Crucible and hadron recipes. */
    private static void registerCrucibleAndHadron() {
        try {
            com.hbmspace.inventory.recipes.tweakers.CrucibleRecipesTweaker.init();
            logger.info("[hbmspace] crucible recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] crucible registration failed", t);
        }

        try {
            com.hbmspace.inventory.recipes.tweakers.HadronRecipesTweaker.init();
            logger.info("[hbmspace] hadron recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] hadron registration failed", t);
        }
    }
    /** Solidification and vacuum refinery: fluid -> item and oil fraction tables. */
    private static void registerSolidificationAndRefinery() {
        try {
            com.hbmspace.inventory.recipes.tweakers.SolidificationRecipesTweaker.init();
            com.hbmspace.inventory.recipes.tweakers.RefineryRecipesTweaker.init();
            logger.info("[hbmspace] solidification and vacuum refinery recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] solidification/refinery registration failed", t);
        }
    }
    /** Hydrotreating, reforming and cracking: oil processing for the addon's fluids. */
    private static void registerFluidChainRecipes() {
        try {
            com.hbmspace.inventory.recipes.tweakers.HydrotreatingRecipesTweaker.init();
            com.hbmspace.inventory.recipes.tweakers.ReformingRecipesTweaker.init();
            com.hbmspace.inventory.recipes.tweakers.CrackingRecipesTweaker.init();
            logger.info("[hbmspace] hydrotreating, reforming and cracking recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] fluid chain registration failed", t);
        }
    }
    /** SILEX, soldering and crystallizer. */
    private static void registerSilexSolderingCrystallizer() {
        try {
            com.hbmspace.inventory.recipes.tweakers.SILEXRecipesTweaker.init();
            logger.info("[hbmspace] SILEX recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] SILEX registration failed", t);
        }

        try {
            com.hbmspace.inventory.recipes.tweakers.SolderingRecipesTweaker.init();
            com.hbmspace.compat.recipes.SpaceSoldering.commit();
            logger.info("[hbmspace] soldering recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] soldering registration failed", t);
        }

        try {
            com.hbmspace.inventory.recipes.tweakers.CrystallizerRecipesTweaker.init();
            logger.info("[hbmspace] crystallizer recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] crystallizer registration failed", t);
        }
    }
    /** Arc welder and shredder: CE recipe lists/maps with the same shape, different owners. */
    private static void registerWelderShredder() {
        try {
            com.hbmspace.inventory.recipes.tweakers.ArcWelderRecipesTweaker.init();
            logger.info("[hbmspace] arc welder recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] arc welder registration failed", t);
        }

        try {
            com.hbmspace.inventory.recipes.tweakers.ShredderRecipesTweaker.init();
            logger.info("[hbmspace] shredder recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] shredder registration failed", t);
        }
    }
    /** Centrifuge and press: keys/outputs are the same objects, only the registries differ. */
    private static void registerCentrifugeAndPress() {
        try {
            com.hbmspace.inventory.recipes.tweakers.CentrifugeRecipesTweaker.init();
            com.hbmspace.inventory.recipes.tweakers.PressRecipesTweaker.init();
            logger.info("[hbmspace] centrifuge and press recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] centrifuge/press registration failed", t);
        }
    }
    /** Air separation / oil fractions: small maps in Extended, straight writes once fluids are converted. */
    private static void registerLiquefactionAndFraction() {
        try {
            com.hbmspace.inventory.recipes.tweakers.LiquefactionRecipesTweaker.init();
            com.hbmspace.inventory.recipes.tweakers.FractionRecipesTweaker.init();
            logger.info("[hbmspace] liquefaction and fraction recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] liquefaction/fraction registration failed", t);
        }
    }
    /** Mixer recipes: the addon's own fluids (vinyl, aqueous copper, ...) come from here. */
    private static void registerMixerRecipes() {
        try {
            com.hbmspace.inventory.recipes.tweakers.MixerRecipesTweaker.init();
            logger.info("[hbmspace] mixer recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] mixer recipe registration failed", t);
        }
    }
    /** Chemical plant recipes, same story as the assembler ones. */
    private static void registerChemplantRecipes() {
        try {
            com.hbmspace.inventory.recipes.tweakers.ChemicalPlantRecipesTweaker.init();
            logger.info("[hbmspace] chemplant recipes registered");
        } catch(Throwable t) {
            logger.error("[hbmspace] chemplant recipe registration failed", t);
        }
    }

    /** Moves every item registered by this addon into its own creative tab. */
    private static void assignCreativeTab() {
        if (tabSpace == null) return;
        for (Item item : net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS) {
            net.minecraft.util.ResourceLocation name = item.getRegistryName();
            if (name != null && Tags.MODID.equals(name.getNamespace())) {
                item.setCreativeTab(tabSpace);
            }
        }
    }

    private static void registerLegacyAnvilRecipeTweaker() {
        invokeLegacyRecipeTweaker("com.hbmspace.inventory.recipes.tweakers.AnvilRecipeTweaker", "registerListener");
    }

    private static void initLegacyRecipeTweakers() {
        invokeLegacyRecipeTweaker("com.hbmspace.inventory.recipes.tweakers.RecipeTweakerManager", "initRecipeTweakers");
    }

    private static void invokeLegacyRecipeTweaker(String className, String methodName) {
        if (!HbmCompat.hasLegacyRecipeTweakerApi()) {
            return;
        }

        try {
            Class<?> clazz = Class.forName(className, false, SpaceMain.class.getClassLoader());
            clazz.getMethod(methodName).invoke(null);
        } catch (Throwable ignored) {
        }
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        registerAssemblyRecipes();
        registerChemplantRecipes();
        registerMixerRecipes();
        registerLiquefactionAndFraction();
        registerCentrifugeAndPress();
        registerWelderShredder();
        registerSilexSolderingCrystallizer();
        registerFluidChainRecipes();
        registerSolidificationAndRefinery();
        registerCrucibleAndHadron();
        registerCyclotronRecipes();
        registerAnvilRecipes();

        ModFluidsSpace.setFromRegistry();

        new OreLayer3DSpace(ModBlocksSpace.stone_resource, BlockEnumsSpace.EnumStoneType.CONGLOMERATE.ordinal()).setDimension(SpaceConfig.moonDimension).setScaleH(0.04D).setScaleV(0.25D).setThreshold(220);
        new OreLayer3DSpace(ModBlocksSpace.stone_resource, BlockEnumsSpace.EnumStoneType.CONGLOMERATE.ordinal()).setDimension(SpaceConfig.ikeDimension).setScaleH(0.04D).setScaleV(0.25D).setThreshold(220);
        new OreLayer3DSpace(ModBlocksSpace.stone_resource, BlockEnumsSpace.EnumStoneType.CONGLOMERATE.ordinal()).setDimension(SpaceConfig.minmusDimension).setScaleH(0.04D).setScaleV(0.25D).setThreshold(220);

        PlanetGen.init();
        proxy.postInit(event);
        if(event.getSide() == Side.SERVER) RocketStruct.registerServerParts(); // fuck me, parts were registered on client but NOT on server

        WorldTypeTeleport.init();
    }

    @EventHandler
    public void serverStarting(FMLServerStartingEvent evt) {
        evt.registerServerCommand(new CommandSpaceTP());
        evt.registerServerCommand(new CommandStations());
        evt.registerServerCommand(new CommandTotalTime());
    }

    // Th3_Sl1ze: Either I'm blind or there are no annotations for specifying dependency version..
    // This is for reverse compat. Yes, I'm gonna do that. Cuz why not?
    public static boolean checkNTMVersion(String versionSpec) {
        ModContainer mod = Loader.instance().getIndexedModList().get("hbm");
        if (mod != null) {
            try {
                VersionRange range = VersionRange.createFromVersionSpec(versionSpec);
                ArtifactVersion currentVersion = mod.getProcessedVersion();
                if (range.containsVersion(currentVersion)) {
                    return true;
                }

                String extractedVersion = extractComparableVersion(mod.getVersion());
                return extractedVersion != null && range.containsVersion(new DefaultArtifactVersion("hbm", extractedVersion));
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    private static String extractComparableVersion(String version) {
        if (version == null) {
            return null;
        }

        String lastVersionNumber = null;
        Matcher matcher = VERSION_NUMBER_PATTERN.matcher(version);
        while (matcher.find()) {
            lastVersionNumber = matcher.group(1);
        }

        return lastVersionNumber;
    }
}
