package com.courier.thermobag.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ClientBagData {
    private static final Map<UUID, ItemStack> EQUIPPED_BAGS = new HashMap<>();

    private ClientBagData() {
    }

    public static void set(UUID playerId, ItemStack bag) {
        if (bag == null || bag.isEmpty()) {
            EQUIPPED_BAGS.remove(playerId);
        } else {
            EQUIPPED_BAGS.put(playerId, bag.copy());
        }
    }

    public static ItemStack get(UUID playerId) {
        return EQUIPPED_BAGS.getOrDefault(playerId, ItemStack.EMPTY);
    }

    public static ItemStack getSelf() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player == null ? ItemStack.EMPTY : get(minecraft.player.getUUID());
    }

    public static void clear() {
        EQUIPPED_BAGS.clear();
    }
}
