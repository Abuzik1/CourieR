package com.courier.thermobag.bag;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class OrderRewardManager {
    private OrderRewardManager() {
    }

    /**
     * Calculates the emerald reward for one order. The value is stored on the order
     * at generation time so it cannot be changed by the client later.
     */
    public static int calculateReward(OrderItemPool.Entry entry, int required, RandomSource random) {
        int maxStack = Math.max(1, new ItemStack(entry.item()).getMaxStackSize());
        double fill = Mth.clamp(required / (double) maxStack, 0.0D, 1.0D);
        double score = entry.value() * (0.6D + 0.8D * fill);
        int base = Mth.clamp((int) Math.round(score), 1, 4);
        int reward = base + random.nextInt(2);
        return Mth.clamp(reward, 1, 5);
    }

    public static void giveEmeralds(ServerPlayer player, int amount) {
        if (amount <= 0) {
            return;
        }
        ItemStack emeralds = new ItemStack(Items.EMERALD, amount);
        if (!player.getInventory().add(emeralds)) {
            if (!emeralds.isEmpty()) {
                player.drop(emeralds, false);
            }
        }
    }
}
