package com.hbmspace.handler.jei;

import com.hbm.inventory.fluid.Fluids;
import com.hbmspace.compat.HbmFluidIconCompat;
import com.hbmspace.dim.CelestialBody;
import com.hbmspace.dim.SolarSystem;
import com.hbmspace.dim.trait.CBT_Atmosphere;
import com.hbmspace.dim.trait.CBT_Water;
import com.hbmspace.lib.HbmCompat;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;

public class CelestialJeiRecipes {
    public static HashMap<Object, Object> getAtmoRecipes() {
        HashMap<Object, Object> map = new HashMap<>();

        for (SolarSystem.Body bodyEnum : SolarSystem.Body.values()) {
            CelestialBody body = bodyEnum.getBody();
            if (body == null) continue;

            CBT_Atmosphere atmosphere = body.getDefaultTrait(CBT_Atmosphere.class);
            if (atmosphere == null) continue;

            ItemStack[] outputs = new ItemStack[atmosphere.fluids.size()];
            for (int i = 0; i < outputs.length; i++) {
                CBT_Atmosphere.FluidEntry entry = atmosphere.fluids.get(i);
                outputs[i] = HbmFluidIconCompat.make(entry.fluid, (int) entry.pressure);
            }

            map.put(body, outputs);
        }

        return map;
    }

    public static HashMap<Object, Object> getBedrockRecipes() {
        HashMap<Object, Object> map = new HashMap<>();
        ItemStack bedrockOre = HbmCompat.isModernNtmExtended()
                ? HbmCompat.modItemStack("ore_bedrock", "bedrock_ore_base")
                : HbmCompat.modItemStack("bedrock_ore_base", "ore_bedrock");

        for (SolarSystem.Body bodyEnum : SolarSystem.Body.values()) {
            CelestialBody body = bodyEnum.getBody();
            if (body == null) continue;

            ArrayList<ItemStack> outputs = new ArrayList<>();

            if (!bedrockOre.isEmpty()) {
                ItemStack stack = bedrockOre.copy();
                if (!HbmCompat.isModernNtmExtended()) {
                    stack.setItemDamage(bodyEnum.ordinal());
                }
                outputs.add(stack);
            }

            if (body.hasIce) {
                outputs.add(new ItemStack(Blocks.PACKED_ICE, 32));
            }

            if (!outputs.isEmpty()) {
                map.put(body, outputs.toArray(new ItemStack[0]));
            }
        }

        return map;
    }

    public static HashMap<Object, Object> getOilRecipes() {
        HashMap<Object, Object> map = new HashMap<>();

        for (SolarSystem.Body bodyEnum : SolarSystem.Body.values()) {
            CelestialBody body = bodyEnum.getBody();
            if (body == null) continue;

            ArrayList<ItemStack> outputs = new ArrayList<>();

            switch (bodyEnum) {
                case KERBIN:
                case DUNA:
                    outputs.add(HbmFluidIconCompat.make(Fluids.OIL, 1000));
                    outputs.add(HbmFluidIconCompat.make(Fluids.GAS, 200));
                    break;
                case EVE:
                    outputs.add(HbmFluidIconCompat.make(Fluids.GAS, 1000));
                    outputs.add(HbmFluidIconCompat.make(Fluids.PETROLEUM, 200));
                    break;
                case LAYTHE:
                    outputs.add(HbmFluidIconCompat.make(Fluids.OIL_DS, 1000));
                    outputs.add(HbmFluidIconCompat.make(Fluids.GAS, 200));
                    break;
                case TEKTO:
                    outputs.add(HbmFluidIconCompat.make(com.hbmspace.inventory.fluid.Fluids.TCRUDE, 1000));
                    outputs.add(HbmFluidIconCompat.make(com.hbmspace.inventory.fluid.Fluids.HGAS, 200));
                    break;
                case MUN:
                case MINMUS:
                case IKE:
                    outputs.add(HbmFluidIconCompat.make(com.hbmspace.inventory.fluid.Fluids.BRINE, 1000));
                    break;
                default: break;
            }

            if (outputs.isEmpty()) continue;

            map.put(body, outputs.toArray(new ItemStack[0]));
        }

        return map;
    }

    // Th3_Sl1ze: yes, I intended to name it "walter"
    public static HashMap<Object, Object> getWalterRecipes() {
        HashMap<Object, Object> map = new HashMap<>();

        for (SolarSystem.Body bodyEnum : SolarSystem.Body.values()) {
            CelestialBody body = bodyEnum.getBody();
            if (body == null) continue;

            CBT_Water table = body.getDefaultTrait(CBT_Water.class);
            if (table == null) continue;

            map.put(body, HbmFluidIconCompat.make(table.fluid, table.fluid == Fluids.WATER ? 10_000 : 1_000));
        }

        return map;
    }
}
