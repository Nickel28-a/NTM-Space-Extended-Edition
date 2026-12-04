package com.hbmspace.items.weapon;

import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemMissile;
import com.hbm.util.I18nUtil;
import com.hbmspace.items.ModItemsSpace;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

// Th3_Sl1ze: a space version, of course. We're changing some attributes slightly here
// I thought of mixin for injecting the required attributes onto existing parts, but then I thought... eh, that will look like a fucking spaghetti
public class ItemCustomMissilePart extends ItemMissile {

    public static final MissileToken FUEL_ANY = new MissileToken("ANY", TextFormatting.GRAY, "item.custom_missile_part.fuel.any");
    public static final MissileToken FUEL_HYDRAZINE = new MissileToken("HYDRAZINE", TextFormatting.AQUA, "item.custom_missile_part.fuel.hydrazine");
    public static final MissileToken FUEL_METHALOX = new MissileToken("METHALOX", TextFormatting.YELLOW, "item.custom_missile_part.fuel.methalox");
    public static final MissileToken FUEL_KEROLOX = new MissileToken("KEROLOX", TextFormatting.LIGHT_PURPLE, "item.custom_missile_part.fuel.kerolox");
    public static final MissileToken WARHEAD_APOLLO = new MissileToken("APOLLO", TextFormatting.GRAY, "item.custom_missile_part.warhead.apollo");
    public static final MissileToken WARHEAD_SATELLITE = new MissileToken("SATELLITE", TextFormatting.GRAY, "item.custom_missile_part.warhead.satellite");

    public int massKg;
    protected String title;
    protected String author;
    protected String witty;

    /**
     * == Chips ==
     * [0]: inaccuracy
     *
     * == Warheads ==
     * [0]: type
     * [1]: strength/radius/cluster count
     * [2]: weight
     *
     * == Fuselages ==
     * [0]: type
     * [1]: tank size
     *
     * == Stability ==
     * [0]: inaccuracy mod
     *
     * == Thrusters ===
     * [0]: type
     * [1]: consumption
     * [2]: lift strength
     * ROCKET SPECIFIC
     * [3]: thrust (N)
     * [4]: ISP (s)
     */

    public ItemCustomMissilePart(String s) {
        super(s);
        ModItems.ALL_ITEMS.remove(this);
        ModItemsSpace.ALL_ITEMS.add(this);
        setMaxStackSize(64);
    }

    public ItemCustomMissilePart makeChip(float inaccuracy) {
        this.type = ItemMissile.PartType.CHIP;
        this.top = ItemMissile.PartSize.ANY;
        this.bottom = ItemMissile.PartSize.ANY;
        this.attributes = new Object[]{inaccuracy};
        parts.put(this.hashCode(), this);
        return this;
    }

    public ItemCustomMissilePart makeWarhead(WarheadType type, float punch, int weight, PartSize size) {
        return makeWarhead((Object) type, punch, weight, size);
    }

    public ItemCustomMissilePart makeWarhead(Object type, float punch, int weight, PartSize size) {
        this.type = ItemMissile.PartType.WARHEAD;
        this.top = ItemMissile.PartSize.NONE;
        this.bottom = size;
        this.massKg = weight;
        this.attributes = new Object[]{type, punch};
        parts.put(this.hashCode(), this);
        return this;
    }

    public ItemCustomMissilePart makeFuselage(FuelType type, float fuel, int mass, PartSize top, PartSize bottom) {
        return makeFuselage((Object) type, fuel, mass, top, bottom);
    }

    public ItemCustomMissilePart makeFuselage(Object type, float fuel, int mass, PartSize top, PartSize bottom) {
        this.type = ItemMissile.PartType.FUSELAGE;
        this.top = top;
        this.bottom = bottom;
        this.massKg = mass;
        this.attributes = new Object[]{type, fuel};
        parts.put(this.hashCode(), this);
        return this;
    }

    public ItemCustomMissilePart makeStability(float inaccuracy, PartSize size) {
        this.type = ItemMissile.PartType.FINS;
        this.top = size;
        this.bottom = size;
        this.attributes = new Object[]{inaccuracy};
        parts.put(this.hashCode(), this);
        return this;
    }

    public ItemCustomMissilePart makeThruster(FuelType type, float consumption, float lift, PartSize size, int thrust, int mass, int isp) {
        return makeThruster((Object) type, consumption, lift, size, thrust, mass, isp);
    }

    public ItemCustomMissilePart makeThruster(Object type, float consumption, float lift, PartSize size, int thrust, int mass, int isp) {
        this.type = PartType.THRUSTER;
        this.top = size;
        this.bottom = PartSize.NONE;
        this.massKg = mass;
        this.attributes = new Object[] { type, consumption, lift, thrust, isp };
        parts.put(this.hashCode(), this);

        return this;
    }

    public static final Map<Item, Object[]> THRUSTER_ATTRIBUTES = new HashMap<>();

    public static void initSpaceThrusters() {
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_10_kerosene, new Object[] { ItemMissile.FuelType.KEROSENE, 1F, 1_500, 16_000, 308 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_10_solid,    new Object[] { ItemMissile.FuelType.SOLID,    1F, 1_500, 60_000, 195 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_10_xenon,    new Object[] { ItemMissile.FuelType.XENON,    1F, 1_500, 2_000, 4200 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_15_kerosene,    new Object[] { ItemMissile.FuelType.KEROSENE,    1F, 7_500,   120_000, 308 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_15_kerosene_dual,    new Object[] { ItemMissile.FuelType.KEROSENE,    1F, 2_500,   200_000, 308 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_15_kerosene_triple,    new Object[] { ItemMissile.FuelType.KEROSENE,    1F, 5_000,   280_000, 308 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_15_solid,    new Object[] { ItemMissile.FuelType.SOLID,    1F, 5_000,   220_000, 195 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_15_solid_hexdecuple,    new Object[] { ItemMissile.FuelType.SOLID,    1F, 5_000,   260_000, 195 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_15_hydrogen,    new Object[] { ItemMissile.FuelType.HYDROGEN,    1F, 7_500,   100_000, 380 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_15_hydrogen_dual,    new Object[] { ItemMissile.FuelType.HYDROGEN,    1F, 2_500,   200_000, 380 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_15_balefire_short,    new Object[] { ItemMissile.FuelType.BALEFIRE,    1F, 5_000,   800_000, 666 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_15_balefire,    new Object[] { ItemMissile.FuelType.BALEFIRE,    1F, 5_000,   1_000_000, 666 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_15_balefire_large,    new Object[] { ItemMissile.FuelType.BALEFIRE,    1F, 7_500,   1_200_000, 666 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_15_balefire_large_rad,    new Object[] { ItemMissile.FuelType.BALEFIRE,    1F, 7_500,   1_200_000, 666 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_20_kerosene,    new Object[] { ItemMissile.FuelType.KEROSENE,    1F, 100_000,   1_536_000, 308 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_20_kerosene_dual,    new Object[] { ItemMissile.FuelType.KEROSENE,    1F, 100_000,   1_934_000, 308 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_20_kerosene_triple,    new Object[] { ItemMissile.FuelType.KEROSENE,    1F, 100_000,   2_542_000, 308 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_20_solid,    new Object[] { ItemMissile.FuelType.SOLID,    1F, 100_000,   1_400_000, 195 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_20_solid_multi,    new Object[] { ItemMissile.FuelType.SOLID,    1F, 100_000,   1_830_000, 195 });
        THRUSTER_ATTRIBUTES.put(ModItems.mp_thruster_20_solid_multier,    new Object[] { ItemMissile.FuelType.SOLID,    1F, 100_000,   2_320_000, 195 });
    }

    @Override
    public void addInformation(ItemStack stack, World worldIn, List<String> list, ITooltipFlag flagIn) {
        if(this == ModItemsSpace.rp_pod_20) return;

        if(title != null)
            list.add(TextFormatting.DARK_PURPLE + "\"" + title + "\"");

        try {
            switch (type) {
                case CHIP ->
                        list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.inaccuracy") + ": " + TextFormatting.GRAY + (Float) attributes[0] * 100 + "%");
                case WARHEAD -> {
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.size") + ": " + TextFormatting.GRAY + getSize(bottom));
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.type") + ": " + TextFormatting.GRAY + getWarheadName(attributes[0]));
                    if (!isSpaceRocketWarhead(attributes[0]))
                        list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.strength") + ": " + TextFormatting.GRAY + attributes[1]);
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.mass") + ": " + TextFormatting.GRAY + massKg + "kg");
                }
                case FUSELAGE -> {
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.topSize") + ": " + TextFormatting.GRAY + getSize(top));
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.bottomSize") + ": " + TextFormatting.GRAY + getSize(bottom));
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.fuelType") + ": " + TextFormatting.GRAY + getFuelName());
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.fuelAmount") + ": " + TextFormatting.GRAY + attributes[1] + "mB");
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.mass") + ": " + TextFormatting.GRAY + massKg + "kg");
                }
                case FINS -> {
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.size") + ": " + TextFormatting.GRAY + getSize(top));
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.inaccuracy") + ": " + TextFormatting.GRAY + (Float) attributes[0] * 100 + "%");
                }
                case THRUSTER -> {
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.size") + ": " + TextFormatting.GRAY + getSize(top));
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.fuelType") + ": " + TextFormatting.GRAY + getFuelName());
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.fuelConsumption") + ": " + TextFormatting.GRAY + attributes[1] + "l/tick");
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.maxPayload") + ": " + TextFormatting.GRAY + attributes[2] + "kg");
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.thrust") + ": " + TextFormatting.GRAY + attributes[3] + "N");
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.isp") + ": " + TextFormatting.GRAY + attributes[4] + "s");
                    list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.mass") + ": " + TextFormatting.GRAY + massKg + "kg");
                }
            }
        } catch(Exception ex) {
            list.add(I18nUtil.resolveKey("error.generic"));
        }

        // if(type != PartType.CHIP)
        // 	list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.health") + ": " + TextFormatting.GRAY + health + "HP");

        if(this.rarity != null)
            list.add(TextFormatting.BOLD + I18nUtil.resolveKey("item.missile.part.rarity") + ": " + TextFormatting.GRAY + this.rarity.name);
        if(author != null)
            list.add(TextFormatting.WHITE + "   " + I18nUtil.resolveKey("item.missile.part.by") + " " + author);
        if(witty != null)
            list.add(TextFormatting.GOLD + "   " + TextFormatting.ITALIC + "\"" + witty + "\"");
    }

    public String getFuelName() {
        return getFuelName(attributes[0]);
    }

    public static boolean isAnyFuel(Object fuel) {
        return fuel == FUEL_ANY || named(fuel, "ANY");
    }

    public static boolean fuelsMatch(Object fuselageFuel, Object thrusterFuel) {
        return isAnyFuel(fuselageFuel) || Objects.equals(fuselageFuel, thrusterFuel) || namedEquals(fuselageFuel, thrusterFuel);
    }

    public static boolean isCapsuleWarhead(Object warhead) {
        return warhead == WARHEAD_APOLLO || named(warhead, "APOLLO");
    }

    public static boolean isSatelliteWarhead(Object warhead) {
        return warhead == WARHEAD_SATELLITE || named(warhead, "SATELLITE");
    }

    public static boolean isSpaceRocketWarhead(Object warhead) {
        return isCapsuleWarhead(warhead) || isSatelliteWarhead(warhead);
    }

    public static int getPartMass(ItemMissile item) {
        if (item instanceof ItemCustomMissilePart) {
            return ((ItemCustomMissilePart) item).massKg;
        }
        return getIntField(item, "mass", 0);
    }

    public static float getTankSize(ItemMissile item) {
        if (item instanceof ItemCustomMissilePart) {
            return numberAt(item.attributes, 1, 0F);
        }
        return invokeFloat(item, "getTankSize", 0F);
    }

    public static int getThrust(ItemMissile item) {
        if (item instanceof ItemCustomMissilePart) {
            return Math.round(numberAt(item.attributes, 3, 0F));
        }
        return invokeInt(item, "getThrust", 0);
    }

    public static int getISP(ItemMissile item) {
        if (item instanceof ItemCustomMissilePart) {
            return Math.round(numberAt(item.attributes, 4, 0F));
        }
        return invokeInt(item, "getISP", 0);
    }

    public static com.hbm.inventory.fluid.FluidType getFuelFluid(ItemMissile item) {
        if (item == null || item.attributes == null || item.attributes.length == 0) return null;
        Object fuel = item.attributes[0];
        if (isAnyFuel(fuel)) return null;
        String name = nameOf(fuel);
        return switch (name) {
            case "KEROSENE", "KEROLOX" -> com.hbm.inventory.fluid.Fluids.KEROSENE;
            case "SOLID" -> com.hbm.inventory.fluid.Fluids.NONE;
            case "HYDROGEN" -> com.hbm.inventory.fluid.Fluids.HYDROGEN;
            case "XENON" -> com.hbm.inventory.fluid.Fluids.XENON;
            case "BALEFIRE" -> com.hbm.inventory.fluid.Fluids.BALEFIRE;
            case "HYDRAZINE" -> com.hbm.inventory.fluid.Fluids.HYDRAZINE;
            case "METHALOX" -> com.hbm.inventory.fluid.Fluids.GAS;
            default -> null;
        };
    }

    public static com.hbm.inventory.fluid.FluidType getOxidizerFluid(ItemMissile item) {
        if (item == null || item.attributes == null || item.attributes.length == 0) return null;
        String name = nameOf(item.attributes[0]);
        return switch (name) {
            case "KEROSENE", "BALEFIRE" -> com.hbm.inventory.fluid.Fluids.PEROXIDE;
            case "HYDROGEN", "METHALOX", "KEROLOX" -> com.hbm.inventory.fluid.Fluids.OXYGEN;
            default -> null;
        };
    }

    @Override
    public ItemCustomMissilePart setAuthor(String author) {
        this.author = author;
        super.setAuthor(author);
        return this;
    }

    @Override
    public ItemCustomMissilePart setTitle(String title) {
        this.title = title;
        super.setTitle(title);
        return this;
    }

    @Override
    public ItemCustomMissilePart setWittyText(String witty) {
        this.witty = witty;
        super.setWittyText(witty);
        return this;
    }

    private String getWarheadName(Object warhead) {
        if (warhead instanceof MissileToken) {
            return ((MissileToken) warhead).localizedName();
        }
        if (warhead instanceof WarheadType) {
            return getWarhead((WarheadType) warhead);
        }
        return TextFormatting.BOLD + I18nUtil.resolveKey("general.na");
    }

    private static String getFuelName(Object fuel) {
        if (fuel instanceof MissileToken) {
            return ((MissileToken) fuel).localizedName();
        }
        if (!(fuel instanceof FuelType)) {
            return TextFormatting.BOLD + I18nUtil.resolveKey("general.na");
        }

        FuelType fuelType = (FuelType) fuel;
        return switch (fuelType) {
            case KEROSENE -> TextFormatting.LIGHT_PURPLE + I18nUtil.resolveKey("item.custom_missile_part.fuel.kerosene");
            case SOLID -> TextFormatting.GOLD + I18nUtil.resolveKey("item.custom_missile_part.fuel.solid");
            case HYDROGEN -> TextFormatting.DARK_AQUA + I18nUtil.resolveKey("item.custom_missile_part.fuel.hydrogen");
            case XENON -> TextFormatting.DARK_PURPLE + I18nUtil.resolveKey("item.custom_missile_part.fuel.xenon");
            case BALEFIRE -> TextFormatting.GREEN + I18nUtil.resolveKey("item.custom_missile_part.fuel.balefire");
            default -> TextFormatting.BOLD + I18nUtil.resolveKey("general.na");
        };
    }

    private static boolean namedEquals(Object left, Object right) {
        return nameOf(left).equals(nameOf(right));
    }

    private static boolean named(Object value, String name) {
        return name.equals(nameOf(value));
    }

    private static String nameOf(Object value) {
        if (value instanceof MissileToken) {
            return ((MissileToken) value).name;
        }
        if (value instanceof Enum<?>) {
            return ((Enum<?>) value).name();
        }
        return "";
    }

    private static float numberAt(Object[] values, int index, float fallback) {
        if (values == null || values.length <= index || !(values[index] instanceof Number)) return fallback;
        return ((Number) values[index]).floatValue();
    }

    private static int getIntField(Object target, String name, int fallback) {
        try {
            java.lang.reflect.Field field = target.getClass().getField(name);
            return field.getInt(target);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return fallback;
        }
    }

    private static int invokeInt(Object target, String name, int fallback) {
        try {
            Object result = target.getClass().getMethod(name).invoke(target);
            return result instanceof Number ? ((Number) result).intValue() : fallback;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return fallback;
        }
    }

    private static float invokeFloat(Object target, String name, float fallback) {
        try {
            Object result = target.getClass().getMethod(name).invoke(target);
            return result instanceof Number ? ((Number) result).floatValue() : fallback;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return fallback;
        }
    }

    public static final class MissileToken {
        private final String name;
        private final TextFormatting color;
        private final String translationKey;

        private MissileToken(String name, TextFormatting color, String translationKey) {
            this.name = name;
            this.color = color;
            this.translationKey = translationKey;
        }

        private String localizedName() {
            return color + I18nUtil.resolveKey(translationKey);
        }
    }
}
