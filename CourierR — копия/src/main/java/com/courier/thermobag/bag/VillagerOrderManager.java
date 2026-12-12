package com.courier.thermobag.bag;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class VillagerOrderManager {
    private VillagerOrderManager() {
    }

    public static int generateOrders(ServerPlayer player, Villager villager, ThermoBagInventory bag,
                                     RandomSource random) {
        // Only one order may be active at a time. A new order can be taken from
        // any villager only after the current one has been delivered.
        if (!bag.getOrders().isEmpty()) {
            return 0;
        }

        int freeSlots = bag.getFreeSlotCount();
        if (freeSlots <= 0) {
            return 0;
        }

        int wanted = 1;
        Set<Item> usedItems = new HashSet<>();
        int generated = 0;

        for (int slot = 0; slot < ThermoBagInventory.SIZE && generated < wanted; slot++) {
            if (!bag.isSlotFree(slot)) {
                continue;
            }
            OrderItemPool.Entry entry = OrderItemPool.randomEntry(random, usedItems);
            if (entry == null) {
                break;
            }
            usedItems.add(entry.item());

            int required = OrderItemPool.randomAmount(entry, random);
            int reward = OrderRewardManager.calculateReward(entry, required, random);
            VillagerOrder order = new VillagerOrder(UUID.randomUUID(), entry.item(), required,
                    villager.getUUID(), villager.getName().getString(), reward, slot);
            if (bag.setOrder(slot, order)) {
                generated++;
            }
        }

        if (generated > 0) {
            bag.save();
        }
        return generated;
    }

    public static int submitReadyOrders(ServerPlayer player, Villager villager, ThermoBagInventory bag) {
        int submitted = 0;
        int emeralds = 0;

        for (int slot = 0; slot < ThermoBagInventory.SIZE; slot++) {
            VillagerOrder order = bag.getOrder(slot);
            if (order == null || !order.getVillagerId().equals(villager.getUUID())) {
                continue;
            }

            // Items for an order may sit in any of the six bag slots.
            if (!bag.deliverOrder(slot)) {
                continue;
            }
            submitted++;
            emeralds += order.getReward();
        }

        if (submitted > 0) {
            bag.refreshCollected();
            bag.save();
            OrderRewardManager.giveEmeralds(player, emeralds);
            player.displayClientMessage(
                    Component.translatable("message.thermobag.submitted", submitted, emeralds), false);
            player.level().playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_YES,
                    SoundSource.NEUTRAL, 1.0F, 1.0F);
        }

        return submitted;
    }
}
