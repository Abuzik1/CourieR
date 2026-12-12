package com.courier.thermobag.event;

import com.courier.thermobag.bag.OrderStatus;
import com.courier.thermobag.bag.ThermoBagInventory;
import com.courier.thermobag.bag.VillagerOrder;
import com.courier.thermobag.capability.CapabilityEvents;
import com.courier.thermobag.capability.ThermoBagCapability;
import com.courier.thermobag.item.ThermoBagItem;
import com.courier.thermobag.network.NetworkHandler;
import com.courier.thermobag.network.packet.S2CHighlightVillagerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Keeps the per-player villager highlight in sync with the active order.
 *
 * <p>The highlighted villager is the one that handed out the order currently
 * stored in the player's worn bag. Because the source of truth is the bag
 * itself, the highlight disappears automatically when the order is delivered,
 * cancelled, cleared by death, or the bag is taken off.</p>
 */
public final class VillagerHighlightTracker {
    private static final Map<UUID, UUID> HIGHLIGHTED = new HashMap<>();

    private VillagerHighlightTracker() {
    }

    public static void tick(ServerPlayer player) {
        UUID target = findTarget(player);
        UUID previous = HIGHLIGHTED.get(player.getUUID());
        if (Objects.equals(target, previous)) {
            return;
        }
        if (target == null) {
            HIGHLIGHTED.remove(player.getUUID());
        } else {
            HIGHLIGHTED.put(player.getUUID(), target);
        }
        NetworkHandler.sendToPlayer(player, new S2CHighlightVillagerPacket(target));
    }

    /** Drops the cached value so the next tick re-sends the real state. */
    public static void forget(UUID playerId) {
        HIGHLIGHTED.remove(playerId);
    }

    @Nullable
    private static UUID findTarget(ServerPlayer player) {
        ThermoBagCapability capability = CapabilityEvents.get(player);
        if (capability == null) {
            return null;
        }
        ItemStack bag = capability.getEquippedBag();
        if (bag.isEmpty() || !(bag.getItem() instanceof ThermoBagItem)) {
            return null;
        }
        for (VillagerOrder order : new ThermoBagInventory(bag).getOrders()) {
            if (order.getStatus() != OrderStatus.COMPLETED) {
                return order.getVillagerId();
            }
        }
        return null;
    }
}
