package com.hbmspace.handler.registires;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbmspace.accessors.ICanSealAccessor;
import com.hbmspace.accessors.IHaveCorrosionProtAccessor;
import com.hbmspace.enums.EnumAddonTypes;
import com.hbmspace.items.ModItemsSpace;
import com.hbmspace.lib.HbmCompat;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.lang.reflect.Field;

public class ModItemsReplaceHandler {

    public static void initReplacings(RegistryEvent.Register<Item> event) {
        replaceInsert(event);
        replaceArmors(event);
        replaceItemBlocks(event);
    }

    private static void replaceInsert(RegistryEvent.Register<Item> event) {
        if (ModItemsSpace.insert_cmb instanceof IHaveCorrosionProtAccessor cmb_corprot) cmb_corprot.withCorrosionProtection();
        if (ModItems.insert_yharonite instanceof IHaveCorrosionProtAccessor yhar_corprot) yhar_corprot.withCorrosionProtection();
        ModItems.ALL_ITEMS.remove(ModItemsSpace.insert_cmb);
        ModItemsSpace.ALL_ITEMS.add(ModItemsSpace.insert_cmb);
        event.getRegistry().register(ModItemsSpace.insert_cmb);
    }

    private static void replaceArmors(RegistryEvent.Register<Item> event) {
        String[] armorPieces = {
                "t51_helmet", "t51_plate", "t51_legs", "t51_boots",
                "steamsuit_helmet", "steamsuit_plate", "steamsuit_legs", "steamsuit_boots",
                "envsuit_helmet", "envsuit_plate", "envsuit_legs", "envsuit_boots",
                "dieselsuit_helmet", "dieselsuit_plate", "dieselsuit_legs", "dieselsuit_boots",
                "trenchmaster_helmet", "trenchmaster_plate", "trenchmaster_legs", "trenchmaster_boots",
                "dns_helmet", "dns_plate", "dns_legs", "dns_boots",
                "fau_helmet", "fau_plate", "fau_legs", "fau_boots",
                "ncrpa_helmet", "ncrpa_plate", "ncrpa_legs", "ncrpa_boots",
                "rpa_helmet", "rpa_plate", "rpa_legs", "rpa_boots",
                "ajr_helmet", "ajr_plate", "ajr_legs", "ajr_boots",
                "ajro_helmet", "ajro_plate", "ajro_legs", "ajro_boots",
                "hev_helmet", "hev_plate", "hev_legs", "hev_boots"
        };

        for(String piece : armorPieces) {
            Item item = HbmCompat.modItem(piece);
            if(item instanceof ICanSealAccessor seal) {
                seal.setSealed(true);
            }
        }
    }

    private static void replaceItemBlocks(RegistryEvent.Register<Item> event) {
        ItemBlock ore_oil_item = new ItemBlock(ModBlocks.ore_oil) {
            @Override
            public int getMetadata(int damage) {
                return damage;
            }
        };
        ore_oil_item.setHasSubtypes(true);
        ore_oil_item.setMaxDamage(0);

        EnumAddonTypes.setInstanceField(net.minecraftforge.registries.IForgeRegistryEntry.Impl.class, "registryName", ore_oil_item, null);

        ore_oil_item.setRegistryName("hbm", "ore_oil");
        event.getRegistry().register(ore_oil_item);
    }
}
