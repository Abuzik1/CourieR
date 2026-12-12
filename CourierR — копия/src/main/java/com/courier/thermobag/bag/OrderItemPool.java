package com.courier.thermobag.bag;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class OrderItemPool {
    public record Entry(Item item, int weight, int maxAmount, int value) {
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();

    static {
        add(Items.DIRT, 12, 64, 1);
        add(Items.GRASS_BLOCK, 6, 32, 1);
        add(Items.STONE, 10, 64, 1);
        add(Items.COBBLESTONE, 10, 64, 1);
        add(Items.DEEPSLATE, 5, 48, 2);
        add(Items.OAK_PLANKS, 8, 64, 1);
        add(Items.SPRUCE_PLANKS, 7, 64, 1);
        add(Items.BIRCH_PLANKS, 7, 64, 1);
        add(Items.JUNGLE_PLANKS, 6, 64, 1);
        add(Items.ACACIA_PLANKS, 6, 64, 1);
        add(Items.DARK_OAK_PLANKS, 6, 64, 1);
        add(Items.STICK, 8, 48, 1);
        add(Items.COAL, 8, 48, 2);
        add(Items.CHARCOAL, 6, 48, 1);
        add(Items.RAW_IRON, 6, 32, 2);
        add(Items.IRON_INGOT, 6, 32, 3);
        add(Items.RAW_GOLD, 4, 24, 3);
        add(Items.GOLD_INGOT, 4, 24, 3);
        add(Items.DIAMOND, 2, 8, 5);
        add(Items.WHEAT, 8, 48, 1);
        add(Items.WHEAT_SEEDS, 7, 48, 1);
        add(Items.CARROT, 6, 48, 1);
        add(Items.POTATO, 6, 48, 1);
        add(Items.BEETROOT, 5, 32, 1);
        add(Items.BREAD, 5, 32, 2);
        add(Items.APPLE, 5, 32, 2);
        add(Items.COOKED_BEEF, 4, 24, 3);
        add(Items.COOKED_PORKCHOP, 4, 24, 3);
        add(Items.COOKED_CHICKEN, 4, 24, 2);
        add(Items.COOKED_MUTTON, 4, 24, 2);
        add(Items.COOKED_COD, 4, 24, 2);
        add(Items.BAKED_POTATO, 4, 24, 2);
        add(Items.EGG, 5, 24, 1);
        add(Items.SUGAR, 4, 32, 1);
        add(Items.PAPER, 4, 32, 1);
        add(Items.BOOK, 3, 16, 2);
        add(Items.LEATHER, 4, 24, 2);
        add(Items.STRING, 4, 24, 2);
        add(Items.FEATHER, 4, 24, 1);
        add(Items.BONE, 4, 24, 1);
        add(Items.FLINT, 4, 24, 1);
        add(Items.CLAY_BALL, 4, 32, 1);
        add(Items.BRICK, 4, 32, 2);
        add(Items.SAND, 6, 48, 1);
        add(Items.GRAVEL, 5, 48, 1);
        add(Items.GLASS, 5, 32, 1);
        add(Items.TORCH, 6, 48, 1);
        add(Items.CHEST, 3, 16, 2);
    }

    private OrderItemPool() {
    }

    private static void add(Item item, int weight, int maxAmount, int value) {
        ENTRIES.add(new Entry(item, weight, maxAmount, value));
    }

    public static Entry randomEntry(RandomSource random, Set<Item> excluded) {
        int totalWeight = 0;
        for (Entry entry : ENTRIES) {
            if (!excluded.contains(entry.item())) {
                totalWeight += entry.weight();
            }
        }
        if (totalWeight <= 0) {
            return null;
        }
        int roll = random.nextInt(totalWeight);
        for (Entry entry : ENTRIES) {
            if (excluded.contains(entry.item())) {
                continue;
            }
            roll -= entry.weight();
            if (roll < 0) {
                return entry;
            }
        }
        return null;
    }

    public static int randomAmount(Entry entry, RandomSource random) {
        int maxStack = Math.max(1, new ItemStack(entry.item()).getMaxStackSize());
        int cap = Math.min(maxStack, entry.maxAmount());
        int min = Math.max(1, cap / 3);
        if (min > cap) {
            min = cap;
        }
        return Mth.nextInt(random, min, cap);
    }

    public static List<Entry> entries() {
        return List.copyOf(ENTRIES);
    }
}
