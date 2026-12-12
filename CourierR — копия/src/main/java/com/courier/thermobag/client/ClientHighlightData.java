package com.courier.thermobag.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Client-side state for the delivery-villager highlight. The server only tells
 * this client which villager belongs to the player's active order; the actual
 * outline is drawn locally, so no other player ever sees it and no real potion
 * effect (icon, particles, timer) is involved.
 */
public final class ClientHighlightData {
    /** Highlight only while the villager is within 15 blocks of the player. */
    private static final double MAX_DISTANCE_SQR = 15.0D * 15.0D;

    @Nullable
    private static UUID highlightedVillager;

    private ClientHighlightData() {
    }

    public static void set(@Nullable UUID villagerId) {
        highlightedVillager = villagerId;
    }

    public static void clear() {
        highlightedVillager = null;
    }

    public static boolean isHighlighted(Entity entity) {
        if (highlightedVillager == null || entity == null
                || !highlightedVillager.equals(entity.getUUID())) {
            return false;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || entity.level() != player.level()) {
            return false;
        }
        return player.distanceToSqr(entity) <= MAX_DISTANCE_SQR;
    }
}
