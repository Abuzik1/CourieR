package com.courier.thermobag.bag;

import com.courier.thermobag.capability.CapabilityEvents;
import com.courier.thermobag.capability.ThermoBagCapability;
import com.courier.thermobag.item.ThermoBagItem;
import com.courier.thermobag.menu.ThermoBagMenu;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

/**
 * Shared cleanup for the two cases where villager orders must vanish:
 * the player dies, or the villager that handed out the order dies.
 */
public final class OrderCleanup {
    private OrderCleanup() {
    }

    public static void clearAllOrders(ServerPlayer player) {
        ThermoBagCapability capability = CapabilityEvents.get(player);
        boolean changed = capability != null && clearBag(capability.getEquippedBag());

        Inventory inventory = player.getInventory();
        for (ItemStack stack : inventory.items) {
            changed |= clearBag(stack);
        }
        for (ItemStack stack : inventory.armor) {
            changed |= clearBag(stack);
        }
        for (ItemStack stack : inventory.offhand) {
            changed |= clearBag(stack);
        }

        finish(player, changed);
    }

    /**
     * Player death: all orders vanish, but the worn bag drops as a normal item
     * with every collected stack still inside. The capability is cleared so the
     * clone event cannot put the same bag back on the respawned player.
     */
    public static void handlePlayerDeath(ServerPlayer player) {
        clearAllOrders(player);

        ThermoBagCapability capability = CapabilityEvents.get(player);
        if (capability == null) {
            return;
        }

        ItemStack equipped = capability.getEquippedBag();
        if (equipped.isEmpty() || !(equipped.getItem() instanceof ThermoBagItem)) {
            capability.setEquippedBag(ItemStack.EMPTY);
            return;
        }

        ItemStack dropped = equipped.copy();
        capability.setEquippedBag(ItemStack.EMPTY);
        player.drop(dropped, true);
    }

    public static void removeOrdersFrom(MinecraftServer server, UUID villagerId) {
        if (server == null || villagerId == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ThermoBagCapability capability = CapabilityEvents.get(player);
            boolean changed = capability != null && clearBagFromVillager(capability.getEquippedBag(), villagerId);

            Inventory inventory = player.getInventory();
            for (ItemStack stack : inventory.items) {
                changed |= clearBagFromVillager(stack, villagerId);
            }
            for (ItemStack stack : inventory.armor) {
                changed |= clearBagFromVillager(stack, villagerId);
            }
            for (ItemStack stack : inventory.offhand) {
                changed |= clearBagFromVillager(stack, villagerId);
            }

            finish(player, changed);
        }
    }

    private static boolean clearBag(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ThermoBagItem)) {
            return false;
        }
        return new ThermoBagInventory(stack).clearOrders();
    }

    private static boolean clearBagFromVillager(ItemStack stack, UUID villagerId) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ThermoBagItem)) {
            return false;
        }
        return new ThermoBagInventory(stack).removeOrdersFrom(villagerId);
    }

    private static void finish(ServerPlayer player, boolean changed) {
        if (!changed) {
            return;
        }
        player.inventoryMenu.broadcastChanges();
        if (player.containerMenu instanceof ThermoBagMenu menu) {
            menu.refreshFromBag();
        }
    }
}
