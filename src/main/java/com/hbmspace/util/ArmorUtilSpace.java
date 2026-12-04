package com.hbmspace.util;

import com.hbm.handler.ArmorModHandler;
import com.hbm.items.gear.ArmorFSB;
import com.hbm.util.ChatBuilder;
import com.hbmspace.accessors.ICanSealAccessor;
import com.hbmspace.accessors.IHaveCorrosionProtAccessor;
import com.hbmspace.dim.trait.CBT_Atmosphere;
import com.hbmspace.handler.atmosphere.ChunkAtmosphereManager;
import com.hbmspace.items.armor.ItemModOxy;
import com.hbmspace.lib.HbmCompat;
import com.hbmspace.lib.PlayerInformCompat;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextFormatting;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class ArmorUtilSpace {

    private static Set<Item> knownNtmSealedArmor;

    public static boolean checkForOxy(EntityLivingBase entity, CBT_Atmosphere atmosphere) {
        if(!(entity instanceof EntityPlayer player)) return ChunkAtmosphereManager.proxy.canBreathe(atmosphere);

        if(player.capabilities.isCreativeMode || player.isSpectator()) return true;

        ItemStack tank = getOxygenTank(player);
        if(tank.isEmpty()) return ChunkAtmosphereManager.proxy.canBreathe(atmosphere);

        // If we have an oxygen tank, block drowning
        boolean isInWater = entity.getAir() < 300;
        boolean canBreatheTank = ((ItemModOxy)tank.getItem()).attemptBreathing(entity, tank, atmosphere, isInWater);

        if(isInWater && canBreatheTank) {
            entity.setAir(300);
        }

        return canBreatheTank;
    }

    public static boolean checkForCorrosion(EntityLivingBase entity, CBT_Atmosphere atmosphere) {
        if(!ChunkAtmosphereManager.proxy.willCorrode(atmosphere)) return false;

        if(!(entity instanceof EntityPlayer player)) return true;

        ItemStack insert = getCorrosionProtection(player);
        if(insert.isEmpty()) {
            boolean isSealed = true; // safe, for now...
            Random rand = entity.getRNG();

            // if we have a full set of armor, deplete that rapidly first before applying damage
            for(int i = 0; i < 4; i++) {
                ItemStack stack = player.inventory.armorInventory.get(i);
                if(!isSealedArmor(stack)) {
                    isSealed = false;
                }

                if(stack.isEmpty()) continue;

                if(rand.nextInt(2) == 0) {
                    stack.setItemDamage(stack.getItemDamage() + 1);
                }

                if(stack.getItemDamage() >= stack.getMaxDamage() || !isFunctionalFsbArmor(stack)) {
                    stack.setCount(0);
                    player.inventory.armorInventory.set(i, ItemStack.EMPTY);
                    entity.world.playSound(null, entity.posX, entity.posY, entity.posZ, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.PLAYERS, 0.2F, 1F);
                }
            }

            if(isSealed && entity instanceof EntityPlayerMP) {
                PlayerInformCompat.send(ChatBuilder.start("").nextTranslation("info.corrosion").color(TextFormatting.RED).flush(), 12, 3000, (EntityPlayerMP) entity);
            }

            return !isSealed;
        }

        return false;
    }

    public static ItemStack getCorrosionProtection(EntityPlayer player) {
        // Check chest piece has a valid insert
        ItemStack chest = player.getItemStackFromSlot(EntityEquipmentSlot.CHEST);
        if(!chest.isEmpty() && ArmorModHandler.hasMods(chest)) {
            ItemStack insertMod = ArmorModHandler.pryMods(chest)[ArmorModHandler.kevlar];
            if(insertMod.isEmpty() || !(insertMod.getItem() instanceof IHaveCorrosionProtAccessor)) return ItemStack.EMPTY;
            if(!((IHaveCorrosionProtAccessor)insertMod.getItem()).getHaveCorProt()) return ItemStack.EMPTY;

            return insertMod;
        }

        return ItemStack.EMPTY;
    }

    public static ItemStack getOxygenTank(EntityPlayer player) {
        // TODO: only require pressure suits in near vacuums, and use regular oxygen tanks otherwise

        // Check that all the armor pieces are sealed
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            if (slot.getSlotType() == EntityEquipmentSlot.Type.ARMOR) {
                ItemStack stack = player.getItemStackFromSlot(slot);
                if (!isSealedArmor(stack)) return ItemStack.EMPTY;
            }
        }

        // Check for a non-empty oxygen tank
        ItemStack helmet = player.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
        if(!helmet.isEmpty() && ArmorModHandler.hasMods(helmet)) {
            ItemStack tankMod = ArmorModHandler.pryMods(helmet)[ArmorModHandler.plate_only];
            if(tankMod == ItemStack.EMPTY || !(tankMod.getItem() instanceof ItemModOxy)) return ItemStack.EMPTY;

            return tankMod;
        }

        return ItemStack.EMPTY;
    }

    public static boolean isSealedArmor(ItemStack stack) {
        if (stack.isEmpty()) return false;

        Item item = stack.getItem();
        if (item instanceof ICanSealAccessor && ((ICanSealAccessor) item).getCanSeal()) {
            return true;
        }

        return isKnownNtmSealedArmor(item);
    }

    private static boolean isFunctionalFsbArmor(ItemStack stack) {
        return stack.getItem() instanceof ArmorFSB && ((ArmorFSB) stack.getItem()).isArmorEnabled(stack);
    }

    private static boolean isKnownNtmSealedArmor(Item item) {
        if (knownNtmSealedArmor == null) {
            knownNtmSealedArmor = new HashSet<>();
            addKnownArmor("t51_helmet", "t51_plate", "t51_legs", "t51_boots");
            addKnownArmor("steamsuit_helmet", "steamsuit_plate", "steamsuit_legs", "steamsuit_boots");
            addKnownArmor("envsuit_helmet", "envsuit_plate", "envsuit_legs", "envsuit_boots");
            addKnownArmor("dieselsuit_helmet", "dieselsuit_plate", "dieselsuit_legs", "dieselsuit_boots");
            addKnownArmor("trenchmaster_helmet", "trenchmaster_plate", "trenchmaster_legs", "trenchmaster_boots");
            addKnownArmor("dns_helmet", "dns_plate", "dns_legs", "dns_boots");
            addKnownArmor("fau_helmet", "fau_plate", "fau_legs", "fau_boots");
            addKnownArmor("ncrpa_helmet", "ncrpa_plate", "ncrpa_legs", "ncrpa_boots");
            addKnownArmor("rpa_helmet", "rpa_plate", "rpa_legs", "rpa_boots");
            addKnownArmor("ajr_helmet", "ajr_plate", "ajr_legs", "ajr_boots");
            addKnownArmor("ajro_helmet", "ajro_plate", "ajro_legs", "ajro_boots");
            addKnownArmor("hev_helmet", "hev_plate", "hev_legs", "hev_boots");
        }

        return knownNtmSealedArmor.contains(item);
    }

    private static void addKnownArmor(String... fieldNames) {
        for (String fieldName : fieldNames) {
            Item item = HbmCompat.modItem(fieldName);
            if (item != null) {
                knownNtmSealedArmor.add(item);
            }
        }
    }
}
