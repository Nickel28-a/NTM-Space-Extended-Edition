package com.hbmspace.render.misc;

import com.hbm.items.ModItems;
import com.hbm.items.weapon.ItemMissile;
import com.hbm.main.ResourceManager;
import com.hbm.render.loader.IModelCustom;
import com.hbm.render.loader.WaveFrontObjectVAO;
import com.hbmspace.items.ModItemsSpace;
import com.hbmspace.main.ResourceManagerSpace;
import com.hbmspace.render.entity.rocket.part.RenderDropPod;
import com.hbmspace.render.entity.rocket.part.RenderRocketPart;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;

public class RocketPart {
    public static HashMap<Integer, RocketPart> parts = new HashMap<>();

    public ItemMissile part;
    public ItemMissile.PartType type;
    public double height;
    public double guiheight;
    public IModelCustom model;
    public IModelCustom deployedModel;
    public ResourceLocation texture;
    public RenderRocketPart renderer;
    private IModelCustom shroudModel;

    private RocketPart(Item item, ItemMissile.PartType type, double height, double guiheight, IModelCustom model, ResourceLocation texture) {
        this.part = item instanceof ItemMissile ? (ItemMissile) item : null;
        this.type = type;
        this.height = height;
        this.guiheight = guiheight;
        this.model = model;
        this.texture = texture;
    }

    private RocketPart withRenderer(RenderRocketPart renderer) {
        this.renderer = renderer;
        return this;
    }

    private RocketPart withDeployed(IModelCustom deployedModel) {
        this.deployedModel = deployedModel;
        return this;
    }

    private RocketPart withShroud(IModelCustom shroudModel) {
        this.shroudModel = shroudModel;
        return this;
    }

    public IModelCustom getShroud() {
        return shroudModel;
    }

    public IModelCustom getModel(boolean deployed) {
        return deployed && deployedModel != null ? deployedModel : model;
    }

    public static void registerClientParts() {
        parts.clear();

        registerPart(ModItemsSpace.sat_war, ItemMissile.PartType.WARHEAD, 7, 5, ResourceManagerSpace.mp_w_fairing, ResourceManagerSpace.mp_w_fairing_tex);
        registerPart(ModItemsSpace.sat_dyson_relay, ItemMissile.PartType.WARHEAD, 7, 5, ResourceManagerSpace.mp_w_fairing, ResourceManagerSpace.mp_w_fairing_tex);

        registerPart(ModItemsSpace.rp_capsule_20, ItemMissile.PartType.WARHEAD, 3.5, 2.25, ResourceManagerSpace.landing_capsule, ResourceManagerSpace.landing_capsule_tex);
        registerPart(ModItemsSpace.rp_station_core_20, ItemMissile.PartType.WARHEAD, 7, 5, ResourceManagerSpace.mp_w_fairing, ResourceManagerSpace.mp_w_fairing_tex);
        registerPart(ModItemsSpace.rp_pod_20, ItemMissile.PartType.WARHEAD, 3.0, 2.25, ResourceManagerSpace.drop_pod, ResourceManagerSpace.drop_pod_tex).withRenderer(new RenderDropPod());

        registerPart(ModItemsSpace.rp_fuselage_20_12_hydrazine, ItemMissile.PartType.FUSELAGE, 10, 8, ResourceManagerSpace.mp_f_20_neo, ResourceManagerSpace.mp_f_20_hydrazine_tex);
        registerPart(ModItemsSpace.rp_fuselage_20_12, ItemMissile.PartType.FUSELAGE, 12, 8, ResourceManagerSpace.mp_f_20_12_usa, ResourceManagerSpace.mp_f_20_kerolox_usa_tex);
        registerPart(ModItemsSpace.rp_fuselage_20_6, ItemMissile.PartType.FUSELAGE, 6, 4.5, ResourceManagerSpace.mp_f_20_6_usa, ResourceManagerSpace.mp_f_20_kerolox_usa_tex);
        registerPart(ModItemsSpace.rp_fuselage_20_3, ItemMissile.PartType.FUSELAGE, 3, 2.5, ResourceManagerSpace.mp_f_20_3_usa, ResourceManagerSpace.mp_f_20_kerolox_tex).withShroud(ResourceManagerSpace.mp_f_20_6_usa);
        registerPart(ModItemsSpace.rp_fuselage_20_1, ItemMissile.PartType.FUSELAGE, 1, 1.5, ResourceManagerSpace.mp_f_20_1_usa, ResourceManagerSpace.mp_f_20_kerolox_tex).withShroud(ResourceManagerSpace.mp_f_20_6_usa);

        registerPart(ModItemsSpace.mp_thruster_20_methalox, ItemMissile.PartType.THRUSTER, 2, 2, ResourceManagerSpace.mp_t_20_kerosene, ResourceManagerSpace.mp_t_20_methalox_tex);
        registerPart(ModItemsSpace.mp_thruster_20_methalox_dual, ItemMissile.PartType.THRUSTER, 2, 2, ResourceManagerSpace.mp_t_20_kerosene_dual, ResourceManagerSpace.mp_t_20_methalox_dual_tex);
        registerPart(ModItemsSpace.mp_thruster_20_methalox_triple, ItemMissile.PartType.THRUSTER, 2, 2, ResourceManagerSpace.mp_t_20_kerosene_triple, ResourceManagerSpace.mp_t_20_methalox_dual_tex);
        registerPart(ModItemsSpace.mp_thruster_20_hydrogen, ItemMissile.PartType.THRUSTER, 2, 2, ResourceManagerSpace.mp_t_20_kerosene, ResourceManagerSpace.mp_t_20_hydrogen_tex);
        registerPart(ModItemsSpace.mp_thruster_20_hydrogen_dual, ItemMissile.PartType.THRUSTER, 2, 2, ResourceManagerSpace.mp_t_20_kerosene_dual, ResourceManagerSpace.mp_t_20_hydrogen_dual_tex);
        registerPart(ModItemsSpace.mp_thruster_20_hydrogen_triple, ItemMissile.PartType.THRUSTER, 2, 2, ResourceManagerSpace.mp_t_20_kerosene_triple, ResourceManagerSpace.mp_t_20_hydrogen_dual_tex);
        // HBM Extended dropped the CE model loader: every base-mod part below used to hit
        // NoSuchFieldError on ResourceManager.mp_t_* / mp_f_* (those fields are now typed with
        // com.hbm.render.amlfrom1710.IModelCustom), which aborted this method and left the
        // addon's landing legs without an item renderer - they showed up as the "missing model"
        // placeholder text. The assembly slots only accept the addon's own parts anyway
        // (see SlotRocket.SlotRocketPart), so there is nothing to register from the base mod.
        registerPart(ModItemsSpace.rp_legs_20, ItemMissile.PartType.FINS, 2.4, 3, ResourceManagerSpace.rp_s_20_leggy, ResourceManager.universal).withDeployed(ResourceManagerSpace.rp_s_20_leggy_deployed);
    }

    public static RocketPart registerPart(Item item, ItemMissile.PartType type, double height, double guiheight, IModelCustom model, ResourceLocation texture) {
        RocketPart part = new RocketPart(item, type, height, guiheight, model, texture);
        parts.put(item.hashCode(), part);
        return part;
    }

    public static RocketPart getPart(ItemStack stack) {
        if(stack == null)
            return null;

        return getPart(stack.getItem());
    }
    public static RocketPart getPart(Item item) {
        if(item == null)
            return null;

        return parts.get(item.hashCode());
    }

    public static RocketPart getPart(int id) {
        if(id <= 0)
            return null;

        return getPart(Item.getItemById(id));
    }

    public static int getId(RocketPart m) {
        if(m == null) return 0;
        return Item.getIdFromItem(m.part);
    }
}
