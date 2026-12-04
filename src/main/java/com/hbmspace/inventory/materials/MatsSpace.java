package com.hbmspace.inventory.materials;

import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.OreDictManager.DictFrame;
import com.hbm.inventory.material.MaterialShapes;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbmspace.inventory.OreDictManagerSpace;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class MatsSpace {

    /* make that >24_000 */
    public static final int _EX = 24_000;

    public static final List<NTMMaterial> SPACE_MATERIALS = new ArrayList<>();

    public static final NTMMaterial MAT_POLYMER = add(existingOrCreate("MAT_POLYMER", _EX + 4, OreDictManager.POLYMER, NTMMaterial.SmeltingBehavior.NOT_SMELTABLE, 0xC8C8C8, 0x686868, 0xC8C8C8, "INGOT", "PLATE"));
    public static final NTMMaterial MAT_RUBBER = add(existingOrCreate("MAT_RUBBER", _EX + 5, OreDictManager.RUBBER, NTMMaterial.SmeltingBehavior.NOT_SMELTABLE, 0x202020, 0x050505, 0x202020, "INGOT", "DUST", "PIPE"));
    public static final NTMMaterial MAT_PVC = add(existingOrCreate("MAT_PVC", _EX + 6, OreDictManager.PVC, NTMMaterial.SmeltingBehavior.NOT_SMELTABLE, 0xF0F0F0, 0x8C8C8C, 0xF0F0F0, "INGOT", "DUST", "PIPE"));

    public static final NTMMaterial MAT_GLOWSTONE = add(makeNonSmeltable(Mats._VS + 5, OreDictManagerSpace.GLOWSTONE, 0xFFFF00, 0x535300, 0xFFFF00, "DUST"));

    public static final NTMMaterial MAT_QUARTZ = add(makeNonSmeltable(1402, OreDictManager.NETHERQUARTZ, 0xF7F5F2, 0x6F5D5A, 0xF7F5F2, "GEM"));
    public static final NTMMaterial MAT_PHOSPHORUS = add(existingOrCreate("MAT_PHOSPHORUS", _EX + 7, OreDictManager.P_RED, NTMMaterial.SmeltingBehavior.NOT_SMELTABLE, 0xB84030, 0x601810, 0xB84030, "DUST"));
    public static final NTMMaterial MAT_PHOSPHORUS_W = add(makeNonSmeltable(1501, OreDictManager.P_WHITE, 0xF5F5ED, 0xC4BD9A, 0xC4BD9A, "DUST"));
    public static final NTMMaterial MAT_NICKEL = add(makeSmeltable(2800, OreDictManagerSpace.NI, 0xE8D1C7, 0x87756E, 0xAE9572, "NUGGET", "DUST", "BLOCK"));
    public static final NTMMaterial MAT_GALLIUM = add(makeSmeltable(3100, OreDictManagerSpace.GALLIUM, 0x52687F, 0x52687F, 0x52687F, "NUGGET", "DUST", "DUSTTINY"));
    public static final NTMMaterial MAT_ZINC = add(makeSmeltable(3000, OreDictManagerSpace.ZI, 0xD7CBDA, 0x7A7277, 0xA79DA8, "NUGGET", "DUST", "WIRE"));
    public static final NTMMaterial MAT_BROMINE = add(makeNonSmeltable(3500, OreDictManager.BR, 0xFF642B, 0x720000, 0xFF642B, "DUST"));
    public static final NTMMaterial MAT_IODINE = add(makeNonSmeltable(5300, OreDictManager.I, 0x7A8796, 0x3F3049, 0x7A8796, "DUST"));
    public static final NTMMaterial MAT_HAFNIUM = add(makeSmeltable(7200, OreDictManagerSpace.HAFNIUM, 0xFFF8C7, 0x2E1600, 0xFFF8C7, "DUST"));
    public static final NTMMaterial MAT_CONGLOMERATE = add(makeAdditive(2993, OreDictManagerSpace.CONGLOMERATE, 0x797979, 0x797979, 0x797979));
    public static final NTMMaterial MAT_IRIDIUM = add(makeSmeltable(7700, OreDictManagerSpace.IRIDIUM, 0xB8D0FF, 0xB8D0FF, 0xB8D0FF, "INGOT"));

    public static final NTMMaterial MAT_AUSTRALIUM = add(makeSmeltable(13800, OreDictManager.AUSTRALIUM, 0xFFFF00, 0x935B00, 0xFFFF00, "INGOT"));
    public static final NTMMaterial MAT_TASMANITE = add(makeSmeltable(13895, OreDictManagerSpace.TASMANITE, 0xFFFF00, 0x935B00, 0xFFFF00, "INGOT"));
    public static final NTMMaterial MAT_AYERITE = add(makeSmeltable(13851, OreDictManagerSpace.AYERITE, 0xFFFF00, 0x935B00, 0xFFFF00, "INGOT"));

    public static final NTMMaterial MAT_BAUXITE = add(existingOrCreate("MAT_BAUXITE", _EX + 10, frame("Bauxite"), NTMMaterial.SmeltingBehavior.ADDITIVE, 0xC7834A, 0x6B3C22, 0xC7834A, "DUST"));
    public static final NTMMaterial MAT_CHLOROCALCITE = add(existingOrCreate("MAT_CHLOROCALCITE", _EX + 11, frame("Chlorocalcite"), NTMMaterial.SmeltingBehavior.ADDITIVE, 0xE7B0A4, 0x7A4541, 0xE7B0A4, "DUST"));
    public static final NTMMaterial MAT_CRYOLITE = add(existingOrCreate("MAT_CRYOLITE", _EX + 12, frame("Cryolite"), NTMMaterial.SmeltingBehavior.ADDITIVE, 0xD6F2FF, 0x6D8996, 0xD6F2FF, "DUST"));
    public static final NTMMaterial MAT_FLUORITE = add(existingOrCreate("MAT_FLUORITE", _EX + 13, OreDictManager.F, NTMMaterial.SmeltingBehavior.ADDITIVE, 0x8FE8B5, 0x456D65, 0x8FE8B5, "GEM", "DUST"));
    public static final NTMMaterial MAT_SODIUM = add(existingOrCreate("MAT_SODIUM", _EX + 14, frame("Sodium"), NTMMaterial.SmeltingBehavior.SMELTABLE, 0xCFD7E7, 0x727987, 0xCFD7E7, "INGOT", "DUST"));
    public static final NTMMaterial MAT_SULFUR = add(existingOrCreate("MAT_SULFUR", _EX + 15, OreDictManager.S, NTMMaterial.SmeltingBehavior.NOT_SMELTABLE, 0xE8D84A, 0x796D1F, 0xE8D84A, "DUST"));
    public static final NTMMaterial MAT_KNO = add(existingOrCreate("MAT_KNO", _EX + 16, OreDictManager.KNO, NTMMaterial.SmeltingBehavior.NOT_SMELTABLE, 0xDAD7C7, 0x6B685E, 0xDAD7C7, "DUST"));
    public static final NTMMaterial MAT_CINNABAR = add(existingOrCreate("MAT_CINNABAR", _EX + 17, OreDictManager.CINNABAR, NTMMaterial.SmeltingBehavior.ADDITIVE, 0xC61E24, 0x5C0C10, 0xC61E24, "DUST", "GEM"));
    public static final NTMMaterial MAT_ASBESTOS = add(existingOrCreate("MAT_ASBESTOS", _EX + 18, OreDictManager.ASBESTOS, NTMMaterial.SmeltingBehavior.ADDITIVE, 0xC9C9B8, 0x66665D, 0xC9C9B8, "DUST"));
    public static final NTMMaterial MAT_BORAX = add(existingOrCreate("MAT_BORAX", _EX + 19, OreDictManager.BORAX, NTMMaterial.SmeltingBehavior.ADDITIVE, 0xE8E2D2, 0x80786B, 0xE8E2D2, "DUST"));
    public static final NTMMaterial MAT_LANTHANIUM = add(existingOrCreate("MAT_LANTHANIUM", _EX + 20, OreDictManager.LA, NTMMaterial.SmeltingBehavior.SMELTABLE, 0xD7D4B0, 0x77745D, 0xD7D4B0, "NUGGET", "INGOT", "DUST"));
    public static final NTMMaterial MAT_SODALITE = add(existingOrCreate("MAT_SODALITE", _EX + 21, frame("Sodalite"), NTMMaterial.SmeltingBehavior.ADDITIVE, 0x3450C0, 0x18265B, 0x3450C0, "GEM", "DUST"));
    public static final NTMMaterial MAT_MOLYSITE = add(existingOrCreate("MAT_MOLYSITE", _EX + 22, frame("Molysite"), NTMMaterial.SmeltingBehavior.ADDITIVE, 0xC86936, 0x633018, 0xC86936, "DUST"));
    public static final NTMMaterial MAT_RAREEARTH = add(existingOrCreate("MAT_RAREEARTH", _EX + 23, OreDictManager.RAREEARTH, NTMMaterial.SmeltingBehavior.ADDITIVE, 0x8E7A56, 0x4B3D2A, 0x8E7A56, "DUST"));
    public static final NTMMaterial MAT_TECHNETIUM = add(existingOrCreate("MAT_TECHNETIUM", _EX + 24, frame("Technetium"), NTMMaterial.SmeltingBehavior.SMELTABLE, 0xB8C0C0, 0x5B6262, 0xB8C0C0, "INGOT", "DUST"));

    // Space extension alloys
    public static final NTMMaterial MAT_GAAS = add(makeSmeltable(_EX, OreDictManagerSpace.GAAS, 0x6F4A57, 0x6F4A57, 0x6F4A57, "NUGGET", "BILLET"));
    public static final NTMMaterial MAT_STAINLESS = add(makeSmeltable(_EX + 1, OreDictManagerSpace.STAINLESS, 0xD8D8D8, 0x474747, 0x4A4A4A, "PLATE", "WELDEDPLATE", "CASTPLATE"));
    public static final NTMMaterial MAT_RICH_MAGMA = add(makeSmeltable(_EX + 2, OreDictManagerSpace.RICHMAGMA, 0x7F7F7F, 0x353555, 0xFF6212));
    public static final NTMMaterial MAT_SEMTEX = add(makeNonSmeltable(_EX + 3, OreDictManagerSpace.SEMTEX, 0xEDAA28, 0x825D16, 0xF0B090, "INGOT"));

    private static NTMMaterial add(NTMMaterial mat) {
        SPACE_MATERIALS.add(mat);
        return mat;
    }

    private static NTMMaterial existingOrCreate(String fieldName, int id, DictFrame dict, NTMMaterial.SmeltingBehavior behavior, int light, int dark, int molten, String... shapes) {
        NTMMaterial existing = existing(fieldName);
        if (existing != null) {
            applyShapes(existing, shapes);
            return existing;
        }

        return makeMaterial(id, dict, behavior, light, dark, molten, shapes);
    }

    private static NTMMaterial existing(String fieldName) {
        try {
            Object value = Mats.class.getField(fieldName).get(null);
            if (value instanceof NTMMaterial material) {
                return material;
            }
        } catch (ReflectiveOperationException | LinkageError ignored) {
        }

        return null;
    }

    private static NTMMaterial makeSmeltable(int id, DictFrame dict, int light, int dark, int molten, String... shapes) {
        return makeMaterial(id, dict, NTMMaterial.SmeltingBehavior.SMELTABLE, light, dark, molten, shapes);
    }

    private static NTMMaterial makeAdditive(int id, DictFrame dict, int light, int dark, int molten, String... shapes) {
        return makeMaterial(id, dict, NTMMaterial.SmeltingBehavior.ADDITIVE, light, dark, molten, shapes);
    }

    private static NTMMaterial makeNonSmeltable(int id, DictFrame dict, int light, int dark, int molten, String... shapes) {
        return makeMaterial(id, dict, NTMMaterial.SmeltingBehavior.NOT_SMELTABLE, light, dark, molten, shapes);
    }

    private static NTMMaterial makeMaterial(int id, DictFrame dict, NTMMaterial.SmeltingBehavior behavior, int light, int dark, int molten, String... shapes) {
        NTMMaterial material = new NTMMaterial(id, dict)
                .smeltable(behavior)
                .setSolidColor(light, dark)
                .setMoltenColor(molten);
        applyShapes(material, shapes);
        return material;
    }

    private static void applyShapes(NTMMaterial material, String... shapeNames) {
        List<MaterialShapes> resolved = new ArrayList<>();

        for (String name : shapeNames) {
            MaterialShapes shape = shape(name);
            if (shape != null) {
                resolved.add(shape);
            }
        }

        if (resolved.isEmpty()) {
            return;
        }

        MaterialShapes[] shapes = resolved.toArray(new MaterialShapes[0]);
        if (!invokeShapeMethod(material, "setShapes", shapes)) {
            invokeShapeMethod(material, "setAutogen", shapes);
        }
    }

    private static boolean invokeShapeMethod(NTMMaterial material, String methodName, MaterialShapes[] shapes) {
        try {
            Method method = NTMMaterial.class.getMethod(methodName, MaterialShapes[].class);
            method.invoke(material, (Object) shapes);
            return true;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }

    private static MaterialShapes shape(String name) {
        try {
            Object value = MaterialShapes.class.getField(name).get(null);
            if (value instanceof MaterialShapes shape) {
                return shape;
            }
        } catch (ReflectiveOperationException | LinkageError ignored) {
        }

        return null;
    }

    private static DictFrame frame(String name) {
        return new DictFrame(name);
    }

    public static void forceInit() {
    }
}
