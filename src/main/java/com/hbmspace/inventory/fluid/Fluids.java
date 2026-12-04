package com.hbmspace.inventory.fluid;

import com.google.common.collect.HashBiMap;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.trait.*;
import com.hbm.render.misc.EnumSymbol;
import com.hbmspace.lib.HbmCompat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;

// Th3_Sl1ze: did I need this? Probably not. But I'd love to be able to properly extract fluidtypes I add
public class Fluids {

    // In case these traits will be useful..
    public static final HashBiMap<String, FluidType> renameMapping = HashBiMap.create();
    public static final FluidTraitSimple.FT_Liquid LIQUID = new FluidTraitSimple.FT_Liquid();
    public static final FluidTraitSimple.FT_Viscous VISCOUS = new FluidTraitSimple.FT_Viscous();
    public static final FluidTraitSimple.FT_Gaseous_ART EVAP = new FluidTraitSimple.FT_Gaseous_ART();
    public static final FluidTraitSimple.FT_Gaseous GASEOUS = new FluidTraitSimple.FT_Gaseous();
    public static final FluidTraitSimple.FT_Plasma PLASMA = new FluidTraitSimple.FT_Plasma();
    public static final FluidTraitSimple.FT_Amat ANTI = new FluidTraitSimple.FT_Amat();
    public static final FluidTraitSimple.FT_LeadContainer LEADCON = new FluidTraitSimple.FT_LeadContainer();
    public static final FluidTraitSimple.FT_NoContainer NOCON = new FluidTraitSimple.FT_NoContainer();
    public static final FluidTraitSimple.FT_NoID NOID = new FluidTraitSimple.FT_NoID();
    public static final FluidTraitSimple.FT_Delicious DELICIOUS = new FluidTraitSimple.FT_Delicious();
    public static final FluidTraitSimple.FT_Unsiphonable UNSIPHONABLE = new FluidTraitSimple.FT_Unsiphonable();
    /* Burns 4x dirtier than regular fuel */
    public static final float SOOT_UNREFINED_OIL = pollutionRate("SOOT_PER_SECOND", 0.1F);
    /* Original baseline, used for most fuels */
    public static final float SOOT_REFINED_OIL = pollutionRate("SOOT_PER_SECOND", 0.025F);
    /* Gasses burn very cleanly */
    public static final float SOOT_GAS = pollutionRate("SOOT_PER_SECOND", 0.005F);
    /* Original baseline for leaded fuels */
    public static final float LEAD_FUEL = pollutionRate("HEAVY_METAL_PER_SECOND", 0.025F);
    /* Poison stat for most petrochemicals */
    public static final float POISON_OIL = pollutionRate("POISON_PER_SECOND", 0.0025F);
    /* Poison stat for horrible chemicals like red mud or phosgene */
    public static final float POISON_EXTREME = pollutionRate("POISON_PER_SECOND", 0.025F);
    /* Poison stat for mostly inert things like carbon dioxide */
    public static final float POISON_MINOR = pollutionRate("POISON_PER_SECOND", 0.001F);
    public static final FT_Polluting P_OIL = polluting("burn", "SOOT", SOOT_UNREFINED_OIL, "release", "POISON", POISON_OIL);
    public static final FT_Polluting P_FUEL = polluting("burn", "SOOT", SOOT_REFINED_OIL, "release", "POISON", POISON_OIL);
    public static final FT_Polluting P_FUEL_LEADED = polluting("burn", "SOOT", SOOT_REFINED_OIL, "burn", "HEAVYMETAL", LEAD_FUEL, "release", "POISON", POISON_OIL, "release", "HEAVYMETAL", LEAD_FUEL * 0.1F);
    public static final FT_Polluting P_GAS = polluting("burn", "SOOT", SOOT_GAS);
    public static final FT_Polluting P_LIQUID_GAS = polluting("burn", "SOOT", SOOT_GAS * 2F);
    public static FluidType EARTHAIR;			//I can't believe it's not compressed air
    public static FluidType BRINE;
    public static FluidType CCL;
    public static FluidType CHLOROETHANE;
    public static FluidType CBENZ;
    public static FluidType VINYL;
    public static FluidType AQUEOUS_COPPER;
    public static FluidType AQUEOUS_NICKEL;
    public static FluidType COPPERSULFATE;
    public static FluidType CONGLOMERA;
    public static FluidType HGAS;
    public static FluidType HALOLIGHT;
    public static FluidType LITHCARBONATE;
    public static FluidType TCRUDE;
    public static FluidType ELBOWGREASE;
    public static FluidType NMASSTETRANOL; //stronger, not suitable for FTL due to its Carbon-Chain content
    public static FluidType NMASS; //weaker, much more suitable for FTL
    public static FluidType SCUTTERBLOOD;
    public static FluidType HTCO4;//we
    public static FluidType NEON;
    public static FluidType ARGON;
    public static FluidType KRYPTON;
    public static FluidType COFFEE;
    public static FluidType TEA;
    public static FluidType HONEY;
    public static FluidType OLIVEOIL;
    public static FluidType FLUORINE; //why not
    public static FluidType DUNAAIR; //yields mostly carbon dioxide with a touch of N2
    public static FluidType TEKTOAIR; // makes methane, and some hydrocarbons too. literally free... //can be distilled for methane, chlorine, aromatics, or can be cracked for chlorine, unsats, and possibly methanol
    public static FluidType JOOLGAS;
    public static FluidType SARNUSGAS;
    public static FluidType UGAS; //urlum
    public static FluidType NGAS;//neidon
    public static FluidType MILK;
    public static FluidType SMILK;
    public static FluidType EVEAIR; // when cryogenically distillated, can yield stuff like mercury, that one chemical pu suggested involving something purple i forgot, and possibly iodine
    public static FluidType KMnO4;
    public static FluidType CHLOROMETHANE; // halogenated natural gas, used in alkylation
    public static FluidType METHANOL; //syngas + methane, or + natgas? or just from cracking natgas? requires an OH hydroxyl group (it's an alcohOL)
    public static FluidType BROMINE; // Aklyl Bromide, cokes into bromide powder and natural gas
    public static FluidType METHYLENE;
    public static FluidType POLYTHYLENE; //this is so that you wont need to go through microcrafting hell on circuits //idea is that rubber solution makes these casts that can then be imprinted in the assembly machine without needing to go through the resources to make the circuits one by one, it would be gated behind oil though.
    public static FluidType HCL;
    public static FluidType AMMONIA;
    public static FluidType BLOODGAS;
    public static FluidType MINSOL;
    public static FluidType NITROGEN;
    public static FluidType EMILK; //ghostycore
    public static FluidType CMILK;
    public static FluidType CREAM;
    public static FluidType DICYANOACETYLENE;//DICYANOACETYLENE
    public static FluidType MORKITE;
    public static FluidType MORKINE; //gaseous morkite
    public static FluidType MSLURRY; // Morkite slurry, similar to MINSOL
    public static FluidType SUPERHEATED_HYDROGEN;
    public static FluidType URANIUM_BROMIDE;
    public static FluidType PLUTONIUM_BROMIDE;
    public static FluidType SCHRABIDIUM_BROMIDE;
    public static FluidType THORIUM_BROMIDE;
    public static FluidType GASEOUS_URANIUM_BROMIDE;
    public static FluidType GASEOUS_PLUTONIUM_BROMIDE;
    public static FluidType GASEOUS_SCHRABIDIUM_BROMIDE;
    public static FluidType GASEOUS_THORIUM_BROMIDE;
    public static FluidType GASEOUS_HYDROGEN;
    public static FluidType GAS_WATZ;
    public static FluidType LITHYDRO;

    public static void init() {
        HbmCompat.ensureLegacyFluids();
        if (EARTHAIR != null) {
            return;
        }

        FluidType existingEarthAir = com.hbm.inventory.fluid.Fluids.fromName("EARTHAIR");
        if (existingEarthAir != null && existingEarthAir != com.hbm.inventory.fluid.Fluids.NONE) {
            populateFromRegistry();
            return;
        }

        int idCounter = 4000;

        EARTHAIR = createFixed("EARTHAIR", 0xD1CEEE, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(GASEOUS);
        CCL = createFixed("CCL", 0x0C3B2F, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(LIQUID, new FT_Corrosive(10));
        CHLOROETHANE = createFixed("CHLOROETHANE", 0xBBA9A0, 2, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(GASEOUS);
        CBENZ = createFixed("CBENZ", 0x91C6BB, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(LIQUID);
        VINYL = createFixed("VINYL", 0xA2A2A2, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(LIQUID);
        AQUEOUS_COPPER = createFixed("AQUEOUS_COPPER", 0x4CC2A2, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(LIQUID, VISCOUS);
        AQUEOUS_NICKEL = createFixed("AQUEOUS_NICKEL", 0xDACEBA, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(LIQUID);
        COPPERSULFATE = createFixed("COPPERSULFATE", 0x55E5CF, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(LIQUID, VISCOUS);
        BRINE = createFixed("BRINE", 0xD1A73E, 3, 3, 3, EnumSymbol.NONE, idCounter++).addTraits(LIQUID, VISCOUS);
        CONGLOMERA = createFixed("CONGLOMERA", 0x364D47, 0, 0, 2, EnumSymbol.NONE, idCounter++).addTraits(LIQUID, VISCOUS);
        HGAS = createFixed("HGAS", 0x999368, 0, 0, 0, EnumSymbol.ACID, idCounter++).addTraits(GASEOUS, new FT_Corrosive(120));
        HALOLIGHT = createFixed("HALOLIGHT", 0xB6F9CF, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(LIQUID);
        LITHCARBONATE = createFixed("LITHCARBONATE", 0xD1CEBE, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(GASEOUS);
        TCRUDE = createFixed("TCRUDE", 0x051914, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(LIQUID);
        ELBOWGREASE = createFixed("ELBOWGREASE",  0xCBC433, 1, 3, 0, EnumSymbol.NONE, idCounter++).addContainers(new com.hbm.inventory.fluid.Fluids.CD_Canister(0xCBC433)).addTraits(new FT_Flammable(600_000), LIQUID);
        NMASSTETRANOL = createFixed("NMASSTETRANOL",0xF1DB0F, 1, 3, 0, EnumSymbol.NONE, idCounter++).addContainers(new com.hbm.inventory.fluid.Fluids.CD_Canister(0xF1DB0F)).addTraits(new FT_Flammable(1_000_000), LIQUID, new FT_Corrosive(70), new FT_Poison(true, 0), new FT_VentRadiation(0.01F));
        NMASS = createFixed("NMASS", 0x53A9F4, 1, 2, 0, EnumSymbol.NONE, idCounter++).addTraits(LIQUID, new FT_Corrosive(10), new FT_Poison(true, 0), new FT_VentRadiation(0.04F));
        SCUTTERBLOOD = createFixed("SCUTTERBLOOD", 0x6C166C, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(LIQUID, VISCOUS, DELICIOUS);
        HTCO4 = createFixed("HTCO4", 0x675454, 1, 3, 0, EnumSymbol.RADIATION, idCounter++).addTraits(LIQUID, new FT_Corrosive(10), new FT_VentRadiation(0.5F));
        NEON = createFixed("NEON", 0xF1F600, 0, 0, 0, EnumSymbol.CROYGENIC, idCounter++).addTraits(GASEOUS);
        ARGON = createFixed("ARGON", 0xFD70D0, 0, 0, 0, EnumSymbol.CROYGENIC, idCounter++).addTraits(GASEOUS);
        KRYPTON = createFixed("KRYPTON", 0x9AC6E6, 0, 0, 0, EnumSymbol.CROYGENIC, idCounter++).addTraits(GASEOUS);
        COFFEE = createFixed("COFFEE", 0x57493D, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(DELICIOUS, LIQUID);
        TEA = createFixed("TEA", 0x76523C, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(DELICIOUS, LIQUID);
        HONEY = createFixed("HONEY", 0xD99A02, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(DELICIOUS, LIQUID);
        OLIVEOIL = createFixed("OLIVEOIL", 0xA9B990, 0, 0, 0, EnumSymbol.NONE, idCounter++).setFFNameOverride("olive_oil").addTraits(DELICIOUS, LIQUID);
        FLUORINE = createFixed("FLUORINE", 0xC5C539, 4, 4, 4, EnumSymbol.OXIDIZER, idCounter++).addTraits(GASEOUS, new FT_Corrosive(40), new FT_Poison(true, 1)).addTraits(new FT_Flammable(10_000));
        DUNAAIR = createFixed("DUNAAIR", 0xD4704E, 3, 0, 0, EnumSymbol.ASPHYXIANT, idCounter++).addTraits(GASEOUS, new FT_Polluting().release(PollutionHandler.PollutionType.POISON, POISON_MINOR));
        TEKTOAIR = createFixed("TEKTOAIR", 0x245F46, 4, 2, 0, EnumSymbol.OXIDIZER, idCounter++).addTraits(GASEOUS, new FT_Poison(true, 1)).addTraits(new FT_Flammable(30_000));
        JOOLGAS = createFixed("JOOLGAS", 0x829F82, 0, 0, 0, EnumSymbol.ASPHYXIANT, idCounter++).addTraits(GASEOUS);
        SARNUSGAS = createFixed("SARNUSGAS", 0xE47D5C, 0, 0, 0, EnumSymbol.ASPHYXIANT, idCounter++).addTraits(GASEOUS);
        UGAS = createFixed("UGAS", 0x718C9A, 0, 0, 0, EnumSymbol.ASPHYXIANT, idCounter++).addTraits(GASEOUS);
        NGAS = createFixed("NGAS", 0x8A668A, 0, 0, 0, EnumSymbol.ASPHYXIANT, idCounter++).addTraits(GASEOUS);
        MILK = createFixed("MILK", 0xCFCFCF, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(DELICIOUS, LIQUID);
        SMILK = createFixed("SMILK", 0xF5DEE4, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(DELICIOUS, LIQUID);
        EVEAIR = createFixed("EVEAIR", 0xDCABF8, 4, 0, 0, EnumSymbol.OXIDIZER, idCounter++).addTraits(GASEOUS, new FT_Corrosive(25), new FT_Poison(true, 1));
        KMnO4 = createFixed("KMnO4", 0x560046, 4, 0, 0, EnumSymbol.ACID, idCounter++).addTraits(LIQUID, new FT_Corrosive(15), new FT_Poison(true, 1));
        CHLOROMETHANE = createFixed("CHLOROMETHANE",0xD3CF9E, 2, 4, 0, EnumSymbol.NONE, idCounter++).addTraits(GASEOUS, new FT_Corrosive(15)).addTraits(new FT_Flammable(50_000));
        METHANOL = createFixed("METHANOL", 0x88739F, 3, 4, 0, EnumSymbol.NONE, idCounter++).addTraits(GASEOUS).addTraits(new FT_Flammable(400_000)).addTraits(new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 600_000), LIQUID);
        BROMINE = createFixed("BROMINE", 0xAF2214, 2, 0, 1, EnumSymbol.NONE, idCounter++).addTraits(LIQUID, VISCOUS, new FT_Corrosive(10));
        METHYLENE = createFixed("METHYLENE", 0xBBA9A0, 2, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(GASEOUS);
        POLYTHYLENE = createFixed("POLYTHYLENE", 0x35302E, 1, 2, 0, EnumSymbol.NONE, idCounter++).addTraits(LIQUID).addTraits(new FT_Flammable(50_000));
        HCL = createFixed("HCL", 0x00D452, 3, 0, 3, EnumSymbol.ACID, idCounter++).setFFNameOverride("hydrochloric_acid").addTraits(new FT_Corrosive(30), LIQUID);
        AMMONIA = createFixed("AMMONIA", 0x00A0F7, 2, 0, 1, EnumSymbol.ASPHYXIANT, idCounter++).addTraits(new FT_Poison(true, 4), GASEOUS);
        BLOODGAS = createFixed("BLOODGAS", 0x591000, 3, 1, 1, EnumSymbol.NONE, idCounter++).addContainers(new com.hbm.inventory.fluid.Fluids.CD_Canister(0x591000)).addTraits(new FT_Flammable(1_000_000), new FT_Combustible(FT_Combustible.FuelGrade.AERO, 2_500_000)).addTraits(LIQUID);
        MINSOL = createFixed("MINSOL", 0xFADF6A, 3, 0, 3, EnumSymbol.ACID, idCounter++).addTraits(new FT_Corrosive(10), LIQUID);
        NITROGEN = createFixed("NITROGEN", 0xB3C6D2, 1, 0, 0, EnumSymbol.CROYGENIC, idCounter++).setTemp(-90).addTraits(LIQUID, EVAP);
        EMILK = createFixed("EMILK", 0xCFCFCF, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(DELICIOUS, LIQUID);
        CMILK = createFixed("CMILK", 0xCFCFCF, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(DELICIOUS, LIQUID);
        CREAM = createFixed("CREAM", 0xCFCFCF, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(DELICIOUS, LIQUID);
        DICYANOACETYLENE = createFixed("DICYANOACETYLENE", 0x675A9F, 1, 2, 1, EnumSymbol.NONE, idCounter++).addTraits(new FT_Flammable(4_000_000), GASEOUS);
        MORKITE = createFixed("MORKITE", 0x333C42, 3, 3, 3, EnumSymbol.NONE, idCounter++).addTraits(new FT_Flammable(60), LIQUID, VISCOUS);
        MORKINE = createFixed("MORKINE", 0x796089, 3, 3, 3, EnumSymbol.NONE, idCounter++).addTraits(new FT_Flammable(200), LIQUID, VISCOUS);
        MSLURRY = createFixed("MSLURRY", 0x364D47, 0, 0, 2, EnumSymbol.NONE, idCounter++).addTraits(LIQUID, VISCOUS);
        SUPERHEATED_HYDROGEN = createFixed("SUPERHEATED_HYDROGEN", 0xE39393, 0, 0, 0, EnumSymbol.NONE, idCounter++).setTemp(2200).addTraits(GASEOUS, NOCON, NOID, new FT_Rocket(900, 700_000));
        URANIUM_BROMIDE = createFixed("URANIUM_BROMIDE", 0xD1CEBE, 0, 0, 0, EnumSymbol.NONE, idCounter++).setTemp(200).addTraits(LIQUID, VISCOUS, new FT_Corrosive(65), new FT_VentRadiation(0.1F));
        PLUTONIUM_BROMIDE = createFixed("PLUTONIUM_BROMIDE", 0x4C4C4C, 0, 0, 0, EnumSymbol.NONE, idCounter++).setTemp(200).addTraits(LIQUID, VISCOUS, new FT_Corrosive(65), new FT_VentRadiation(0.1F));
        SCHRABIDIUM_BROMIDE = createFixed("SCHRABIDIUM_BROMIDE", 0x006B6B, 0, 0, 0, EnumSymbol.NONE, idCounter++).setTemp(200).addTraits(LIQUID, VISCOUS, new FT_Corrosive(65), new FT_VentRadiation(0.1F));
        THORIUM_BROMIDE = createFixed("THORIUM_BROMIDE", 0x7A5542, 0, 0, 0, EnumSymbol.NONE, idCounter++).setTemp(200).addTraits(LIQUID, VISCOUS, new FT_Corrosive(65), new FT_VentRadiation(0.1F));
        GASEOUS_URANIUM_BROMIDE = createFixed("GASEOUS_URANIUM_BROMIDE", 0xD1CEBE, 0, 0, 0, EnumSymbol.NONE, idCounter++).setTemp(2500).addTraits(GASEOUS, NOCON, NOID, new FT_Rocket(1500, 700_000));
        GASEOUS_PLUTONIUM_BROMIDE = createFixed("GASEOUS_PLUTONIUM_BROMIDE", 0x4C4C4C, 0, 0, 0, EnumSymbol.NONE, idCounter++).setTemp(2600).addTraits(GASEOUS, NOCON, NOID, new FT_Rocket(2000, 700_000));
        GASEOUS_SCHRABIDIUM_BROMIDE = createFixed("GASEOUS_SCHRABIDIUM_BROMIDE", 0x006B6B, 0, 0, 0, EnumSymbol.NONE, idCounter++).setTemp(3000).addTraits(GASEOUS, NOCON, NOID, new FT_Rocket(3000, 700_000));
        GASEOUS_THORIUM_BROMIDE = createFixed("GASEOUS_THORIUM_BROMIDE", 0x7A5542, 0, 0, 0, EnumSymbol.NONE, idCounter++).setTemp(2300).addTraits(GASEOUS, NOCON, NOID, new FT_Rocket(1300, 700_000));
        GASEOUS_HYDROGEN = createFixed("GASEOUS_HYDROGEN", 0x4286f4, 3, 4, 0, EnumSymbol.NONE, idCounter++).addTraits(new FT_Flammable(5_000), new FT_Combustible(FT_Combustible.FuelGrade.HIGH, 10_000), GASEOUS, new FT_Rocket(380, 700_000));
        GAS_WATZ = createFixed("GAS_WATZ", 0x86653E, 4, 0, 3, EnumSymbol.ACID, idCounter++).setTemp(2500).addTraits(GASEOUS, NOCON, NOID, new FT_Polluting().release(PollutionHandler.PollutionType.POISON, POISON_EXTREME), new FT_Rocket(1200, 700_000));
        LITHYDRO = createFixed("LITHYDRO", 0xD1CEBE, 0, 0, 0, EnumSymbol.NONE, idCounter++).addTraits(GASEOUS);

        addToMetaOrder(EARTHAIR, CCL, CHLOROETHANE, CBENZ, VINYL, AQUEOUS_COPPER, AQUEOUS_NICKEL, COPPERSULFATE, BRINE, CONGLOMERA, HGAS, HALOLIGHT, LITHCARBONATE, TCRUDE, ELBOWGREASE, NMASSTETRANOL, NMASS, SCUTTERBLOOD, HTCO4, NEON, ARGON, KRYPTON, COFFEE, TEA, HONEY, OLIVEOIL, FLUORINE, DUNAAIR, TEKTOAIR, JOOLGAS, SARNUSGAS, UGAS, NGAS, MILK, SMILK, EVEAIR, KMnO4, CHLOROMETHANE, METHANOL, BROMINE, METHYLENE, POLYTHYLENE, HCL, AMMONIA, BLOODGAS, MINSOL, NITROGEN, EMILK, CMILK, CREAM, DICYANOACETYLENE, MORKITE, MORKINE, MSLURRY, SUPERHEATED_HYDROGEN, URANIUM_BROMIDE, PLUTONIUM_BROMIDE, SCHRABIDIUM_BROMIDE, THORIUM_BROMIDE, GASEOUS_URANIUM_BROMIDE, GASEOUS_PLUTONIUM_BROMIDE, GASEOUS_SCHRABIDIUM_BROMIDE, GASEOUS_THORIUM_BROMIDE, GASEOUS_HYDROGEN, GAS_WATZ, LITHYDRO);

        addHeatTraits();
        registerCalculatedFuels();
    }

    private static void populateFromRegistry() {
        EARTHAIR = fromName("EARTHAIR");
        CCL = fromName("CCL");
        CHLOROETHANE = fromName("CHLOROETHANE");
        CBENZ = fromName("CBENZ");
        VINYL = fromName("VINYL");
        AQUEOUS_COPPER = fromName("AQUEOUS_COPPER");
        AQUEOUS_NICKEL = fromName("AQUEOUS_NICKEL");
        COPPERSULFATE = fromName("COPPERSULFATE");
        BRINE = fromName("BRINE");
        CONGLOMERA = fromName("CONGLOMERA");
        HGAS = fromName("HGAS");
        HALOLIGHT = fromName("HALOLIGHT");
        LITHCARBONATE = fromName("LITHCARBONATE");
        TCRUDE = fromName("TCRUDE");
        ELBOWGREASE = fromName("ELBOWGREASE");
        NMASSTETRANOL = fromName("NMASSTETRANOL");
        NMASS = fromName("NMASS");
        SCUTTERBLOOD = fromName("SCUTTERBLOOD");
        HTCO4 = fromName("HTCO4");
        NEON = fromName("NEON");
        ARGON = fromName("ARGON");
        KRYPTON = fromName("KRYPTON");
        COFFEE = fromName("COFFEE");
        TEA = fromName("TEA");
        HONEY = fromName("HONEY");
        OLIVEOIL = fromName("OLIVEOIL");
        FLUORINE = fromName("FLUORINE");
        DUNAAIR = fromName("DUNAAIR");
        TEKTOAIR = fromName("TEKTOAIR");
        JOOLGAS = fromName("JOOLGAS");
        SARNUSGAS = fromName("SARNUSGAS");
        UGAS = fromName("UGAS");
        NGAS = fromName("NGAS");
        MILK = fromName("MILK");
        SMILK = fromName("SMILK");
        EVEAIR = fromName("EVEAIR");
        KMnO4 = fromName("KMnO4");
        CHLOROMETHANE = fromName("CHLOROMETHANE");
        METHANOL = fromName("METHANOL");
        BROMINE = fromName("BROMINE");
        METHYLENE = fromName("METHYLENE");
        POLYTHYLENE = fromName("POLYTHYLENE");
        HCL = fromName("HCL");
        AMMONIA = fromName("AMMONIA");
        BLOODGAS = fromName("BLOODGAS");
        MINSOL = fromName("MINSOL");
        NITROGEN = fromName("NITROGEN");
        EMILK = fromName("EMILK");
        CMILK = fromName("CMILK");
        CREAM = fromName("CREAM");
        DICYANOACETYLENE = fromName("DICYANOACETYLENE");
        MORKITE = fromName("MORKITE");
        MORKINE = fromName("MORKINE");
        MSLURRY = fromName("MSLURRY");
        SUPERHEATED_HYDROGEN = fromName("SUPERHEATED_HYDROGEN");
        URANIUM_BROMIDE = fromName("URANIUM_BROMIDE");
        PLUTONIUM_BROMIDE = fromName("PLUTONIUM_BROMIDE");
        SCHRABIDIUM_BROMIDE = fromName("SCHRABIDIUM_BROMIDE");
        THORIUM_BROMIDE = fromName("THORIUM_BROMIDE");
        GASEOUS_URANIUM_BROMIDE = fromName("GASEOUS_URANIUM_BROMIDE");
        GASEOUS_PLUTONIUM_BROMIDE = fromName("GASEOUS_PLUTONIUM_BROMIDE");
        GASEOUS_SCHRABIDIUM_BROMIDE = fromName("GASEOUS_SCHRABIDIUM_BROMIDE");
        GASEOUS_THORIUM_BROMIDE = fromName("GASEOUS_THORIUM_BROMIDE");
        GASEOUS_HYDROGEN = fromName("GASEOUS_HYDROGEN");
        GAS_WATZ = fromName("GAS_WATZ");
        LITHYDRO = fromName("LITHYDRO");
    }

    private static FluidType fromName(String name) {
        return com.hbm.inventory.fluid.Fluids.fromName(name);
    }

    private static FluidType createFixed(String name, int color, int p, int f, int r, EnumSymbol symbol, int id) {
        FluidType fluid = new FluidType(name, color, p, f, r, symbol, name.toLowerCase(Locale.US), 0xFFFFFF, id, null);
        fluid.renderWithTint = false;
        return fluid;
    }

    private static void addToMetaOrder(FluidType... fluidTypes) {
        try {
            Field field = com.hbm.inventory.fluid.Fluids.class.getDeclaredField("metaOrder");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<FluidType> metaOrder = (List<FluidType>) field.get(null);
            for (FluidType fluidType : fluidTypes) {
                if (fluidType != null && !metaOrder.contains(fluidType)) {
                    metaOrder.add(fluidType);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void addHeatTraits() {
        com.hbm.inventory.fluid.Fluids.HYDROGEN.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.PWR, 1.0D).addStep(300, 1, SUPERHEATED_HYDROGEN, 1));
        SUPERHEATED_HYDROGEN.addTraits(new FT_Coolable(com.hbm.inventory.fluid.Fluids.HYDROGEN, 1, 1, 300));
        com.hbm.inventory.fluid.Fluids.WATZ.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.PWR, 1.0D).addStep(300, 1, GAS_WATZ, 1), new FT_PWRModerator(1.40D));
        GAS_WATZ.addTraits(new FT_Coolable(com.hbm.inventory.fluid.Fluids.WATZ, 1, 1, 300));
        com.hbm.inventory.fluid.Fluids.WASTEFLUID.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.PWR, 1.0D).addStep(300, 1, com.hbm.inventory.fluid.Fluids.WASTEGAS, 1), new FT_PWRModerator(1.20D));
        com.hbm.inventory.fluid.Fluids.WASTEGAS.addTraits(new FT_Coolable(com.hbm.inventory.fluid.Fluids.WATZ, 1, 1, 300));
        URANIUM_BROMIDE.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.PWR, 1.0D).addStep(300, 1, GASEOUS_URANIUM_BROMIDE, 1), new FT_PWRModerator(1.75D));
        GASEOUS_URANIUM_BROMIDE.addTraits(new FT_Coolable(URANIUM_BROMIDE, 1, 1, 300));
        THORIUM_BROMIDE.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.PWR, 1.0D).addStep(300, 1, GASEOUS_THORIUM_BROMIDE, 1), new FT_PWRModerator(1.50D));
        GASEOUS_THORIUM_BROMIDE.addTraits(new FT_Coolable(THORIUM_BROMIDE, 1, 1, 300));
        com.hbm.inventory.fluid.Fluids.HEAVYWATER.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.PWR, 1.0D).addStep(300, 1, com.hbm.inventory.fluid.Fluids.HEAVYWATER_HOT, 1), new FT_PWRModerator(1.25D));
        com.hbm.inventory.fluid.Fluids.HEAVYWATER_HOT.addTraits(new FT_Coolable(com.hbm.inventory.fluid.Fluids.HEAVYWATER, 1, 1, 300).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0D));
        com.hbm.inventory.fluid.Fluids.SODIUM_HOT.addTraits(new FT_Coolable(com.hbm.inventory.fluid.Fluids.SODIUM, 1, 1, 400).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0D));
        com.hbm.inventory.fluid.Fluids.THORIUM_SALT.addTraits(new FT_Heatable().setEff(FT_Heatable.HeatingType.PWR, 1.0D).addStep(400, 1, com.hbm.inventory.fluid.Fluids.THORIUM_SALT_HOT, 1), new FT_PWRModerator(2.5D));
        com.hbm.inventory.fluid.Fluids.THORIUM_SALT_HOT.addTraits(new FT_Coolable(com.hbm.inventory.fluid.Fluids.THORIUM_SALT_DEPLETED, 1, 1, 400).setEff(FT_Coolable.CoolingType.HEATEXCHANGER, 1.0D));
    }

    private static void registerCalculatedFuels() {
        invokeRegisterCalculatedFuel(BLOODGAS, com.hbm.inventory.fluid.Fluids.KEROSENE.getTrait(FT_Flammable.class).getHeatEnergy() * 0.8, 2.5, FT_Combustible.FuelGrade.AERO);
        invokeRegisterCalculatedFuel(NMASSTETRANOL, com.hbm.inventory.fluid.Fluids.BALEFIRE.getTrait(FT_Flammable.class).getHeatEnergy() * 1000, 10.5, FT_Combustible.FuelGrade.HIGH);
        invokeRegisterCalculatedFuel(DICYANOACETYLENE, (100_000L / 0.15 * 2.0D * 2.0D * 1.1D * 1.25D) + com.hbm.inventory.fluid.Fluids.UNSATURATEDS.getTrait(FT_Flammable.class).getHeatEnergy(), 0, null);
        invokeRegisterCalculatedFuel(METHANOL, 375_000D, 2.5D, FT_Combustible.FuelGrade.HIGH);
    }

    private static void invokeRegisterCalculatedFuel(FluidType type, double base, double combustMult, FT_Combustible.FuelGrade grade) {
        try {
            Method method = com.hbm.inventory.fluid.Fluids.class.getDeclaredMethod("registerCalculatedFuel", FluidType.class, double.class, double.class, FT_Combustible.FuelGrade.class);
            method.setAccessible(true);
            method.invoke(null, type, base, combustMult, grade);
        } catch (Throwable ignored) {
        }
    }

    private static float pollutionRate(String fieldName, float multiplier) {
        if (!HbmCompat.canLoadClass("com.hbm.handler.pollution.PollutionHandler$PollutionType")) {
            return 0F;
        }

        try {
            Class<?> handler = Class.forName("com.hbm.handler.pollution.PollutionHandler", false, Fluids.class.getClassLoader());
            Field field = handler.getField(fieldName);
            return field.getFloat(null) * multiplier;
        } catch (Throwable ignored) {
            return 0F;
        }
    }

    private static FT_Polluting polluting(Object... entries) {
        if (!HbmCompat.canLoadClass("com.hbm.handler.pollution.PollutionHandler$PollutionType")) {
            return null;
        }

        try {
            Class<?> pollutionType = Class.forName("com.hbm.handler.pollution.PollutionHandler$PollutionType", false, Fluids.class.getClassLoader());
            Method burn = FT_Polluting.class.getMethod("burn", pollutionType, float.class);
            Method release = FT_Polluting.class.getMethod("release", pollutionType, float.class);
            FT_Polluting trait = new FT_Polluting();
            for (int i = 0; i + 2 < entries.length; i += 3) {
                String action = (String) entries[i];
                Object type = Enum.valueOf((Class<? extends Enum>) pollutionType.asSubclass(Enum.class), (String) entries[i + 1]);
                float amount = (Float) entries[i + 2];
                (action.equals("burn") ? burn : release).invoke(trait, type, amount);
            }
            return trait;
        } catch (Throwable ignored) {
            return null;
        }
    }

}
