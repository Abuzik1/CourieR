package com.courier.thermobag.event;

import com.courier.thermobag.ThermoBagMod;
import com.courier.thermobag.bag.OrderCleanup;
import com.courier.thermobag.capability.CapabilityEvents;
import com.courier.thermobag.item.BagEquipHelper;
import com.courier.thermobag.item.ThermoBagItem;
import com.courier.thermobag.network.NetworkHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ThermoBagMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommonEvents {
    private CommonEvents() {
    }

    @SubscribeEvent
    public static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            VillagerHighlightTracker.forget(player.getUUID());
            CapabilityEvents.restorePending(player);
            NetworkHandler.broadcastEquippedBag(player);
            NetworkHandler.sendAllEquippedBagsTo(player);
        }
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            VillagerHighlightTracker.forget(player.getUUID());
            NetworkHandler.broadcastEquippedBag(player, ItemStack.EMPTY);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CapabilityEvents.restorePending(player);
            NetworkHandler.broadcastEquippedBag(player);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CapabilityEvents.restorePending(player);
            NetworkHandler.broadcastEquippedBag(player);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target
                && event.getEntity() instanceof ServerPlayer tracker) {
            NetworkHandler.sendEquippedBagTo(tracker, target);
        }
    }

    /**
     * Orders are bound to living villagers and to a living player:
     * the player's death clears every order, and the death of the villager that
     * handed an order out clears that order from all online players' bags.
     */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            OrderCleanup.handlePlayerDeath(player);
            NetworkHandler.broadcastEquippedBag(player);
        } else if (event.getEntity() instanceof Villager villager) {
            MinecraftServer server = villager.getServer();
            if (server != null) {
                OrderCleanup.removeOrdersFrom(server, villager.getUUID());
            }
        }
    }

    /**
     * Keeps the order-villager highlight in sync. The highlight belongs to the
     * order stored in the worn bag, so it is cleared automatically when that
     * order disappears or the bag is taken off.
     */
    @SubscribeEvent
    public static void onPlayerTickHighlight(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        VillagerHighlightTracker.tick(player);
    }

    /**
     * Supports putting the bag into the vanilla chest armour slot: the item is
     * moved into the mod's equipped-bag capability, so the bag renders on the
     * back, can be opened with V and never occupies/replaces the chestplate.
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof ThermoBagItem)) {
            return;
        }

        ItemStack bag = chest.copy();
        player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
        if (!BagEquipHelper.equip(player, bag)) {
            player.setItemSlot(EquipmentSlot.CHEST, bag);
        }
        player.inventoryMenu.broadcastChanges();
    }
}
