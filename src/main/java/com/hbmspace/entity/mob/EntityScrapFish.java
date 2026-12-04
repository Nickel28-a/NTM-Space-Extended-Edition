package com.hbmspace.entity.mob;

import com.hbm.handler.WeightedRandomChestContentFrom1710;

import com.hbmspace.interfaces.AutoRegister;
import net.minecraft.world.World;
@AutoRegister(name = "entity_scrapfish", trackingRange = 80, eggColors = {0xDF9835, 0x510E13})
public class EntityScrapFish extends EntityFish implements IEntityEnumMulti {

    public enum ScrapFish {
        STEEL,
        ALUMINIUM,
        ISOTOPE,
        CADMIUM,
        TECH,
        BLOOD,
        HORROR,
    }

    public ScrapFish type;

    public EntityScrapFish(World world) {
        super(world, 0.8, 4.0F);

        type = ScrapFish.values()[world.rand.nextInt(ScrapFish.values().length)];
    }

    @SuppressWarnings("rawtypes")
    @Override
    public Enum getEnum() {
        return type;
    }

    private static final net.minecraft.item.Item[] SCRAP_DROPS = {
            com.hbm.items.ModItems.scrap, com.hbm.items.ModItems.scrap_oil,
            com.hbm.items.ModItems.plate_iron, com.hbm.items.ModItems.circuit
    };

    @Override
    protected void dropFewItems(boolean wasRecentlyHit, int lootingModifier) {
        // Extended dropped the CE ItemPool, so the machine-parts loot table is replaced by a small
        // hand-picked list of scrap items.
        int j = rand.nextInt(3 + lootingModifier) + 1;

        for(int k = 0; k < j; ++k) {
            this.entityDropItem(new net.minecraft.item.ItemStack(SCRAP_DROPS[rand.nextInt(SCRAP_DROPS.length)]), 0.0F);
        }
    }

}