package com.hbm.itempool;

import com.hbm.handler.WeightedRandomChestContentFrom1710;
import net.minecraft.item.ItemStack;

import java.util.HashMap;
import java.util.Random;

/**
 * Compatibility stub for CE's loot pools.
 *
 * Extended dropped the whole 1.7.10-style pool system; the only remaining caller is the bundled
 * {@code OreEnumUtil#getMeteorTreasure}, which is not reachable from any addon content. The stub keeps
 * the linkage intact and hands out an empty stack instead of crashing.
 */
public class ItemPool {

    public static final HashMap<String, ItemPool> pools = new HashMap<>();

    public String name;
    public WeightedRandomChestContentFrom1710[] pool = new WeightedRandomChestContentFrom1710[0];

    public ItemPool() {
    }

    public ItemPool(String name) {
        this.name = name;
    }

    public static WeightedRandomChestContentFrom1710[] getPool(String name) {
        ItemPool entry = pools.get(name);
        return entry == null || entry.pool == null ? new WeightedRandomChestContentFrom1710[0] : entry.pool;
    }

    public static ItemStack getStack(WeightedRandomChestContentFrom1710[] pool, Random rand) {
        if(pool == null || pool.length == 0) return ItemStack.EMPTY;

        WeightedRandomChestContentFrom1710 entry = net.minecraft.util.WeightedRandom.getRandomItem(rand, java.util.Arrays.asList(pool));
        if(entry == null || entry.theItemId == null) return ItemStack.EMPTY;

        int count = entry.theMinimumChanceToGenerateItem;
        if(entry.theMaximumChanceToGenerateItem > entry.theMinimumChanceToGenerateItem) {
            count += rand.nextInt(entry.theMaximumChanceToGenerateItem - entry.theMinimumChanceToGenerateItem + 1);
        }

        ItemStack stack = entry.theItemId.copy();
        stack.setCount(Math.max(1, count));
        return stack;
    }

    public ItemPool add(net.minecraft.item.Item item, int min, int max, int weight) {
        return add(new ItemStack(item), min, max, weight);
    }

    public ItemPool add(net.minecraft.block.Block block, int min, int max, int weight) {
        return add(new ItemStack(block), min, max, weight);
    }

    public ItemPool add(ItemStack stack, int min, int max, int weight) {
        WeightedRandomChestContentFrom1710[] grown = java.util.Arrays.copyOf(pool, pool.length + 1);
        grown[pool.length] = new WeightedRandomChestContentFrom1710(stack, min, max, weight);
        pool = grown;
        return this;
    }

    public ItemPool build() {
        pools.put(name, this);
        return this;
    }
}
