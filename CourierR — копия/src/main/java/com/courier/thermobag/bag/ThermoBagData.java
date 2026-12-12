package com.courier.thermobag.bag;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.UUID;

public final class ThermoBagData {
    public static final String TAG_DATA = "ThermoBagData";
    public static final String TAG_BAG_ID = "BagId";

    private ThermoBagData() {
    }

    public static CompoundTag getData(ItemStack stack) {
        if (stack.isEmpty()) {
            return new CompoundTag();
        }
        CompoundTag root = stack.getOrCreateTag();
        if (!root.contains(TAG_DATA, Tag.TAG_COMPOUND)) {
            root.put(TAG_DATA, new CompoundTag());
        }
        return root.getCompound(TAG_DATA);
    }

    public static UUID getOrCreateBagId(ItemStack stack) {
        if (stack.isEmpty()) {
            return UUID.randomUUID();
        }
        CompoundTag data = getData(stack);
        UUID id;
        if (data.contains(TAG_BAG_ID, Tag.TAG_INT_ARRAY)) {
            id = data.getUUID(TAG_BAG_ID);
        } else {
            id = UUID.randomUUID();
            data.putUUID(TAG_BAG_ID, id);
        }
        return id;
    }

    public static Optional<UUID> getBagId(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) {
            return Optional.empty();
        }
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(TAG_DATA, Tag.TAG_COMPOUND)) {
            return Optional.empty();
        }
        CompoundTag data = root.getCompound(TAG_DATA);
        if (!data.contains(TAG_BAG_ID, Tag.TAG_INT_ARRAY)) {
            return Optional.empty();
        }
        return Optional.of(data.getUUID(TAG_BAG_ID));
    }
}
