package com.courier.thermobag.capability;

import com.courier.thermobag.item.ThermoBagItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public class ThermoBagCapability {
    private static final String TAG_BAG = "Bag";

    private ItemStack equippedBag = ItemStack.EMPTY;

    public ItemStack getEquippedBag() {
        return this.equippedBag;
    }

    public void setEquippedBag(ItemStack stack) {
        this.equippedBag = stack == null ? ItemStack.EMPTY : stack;
    }

    public boolean hasBag() {
        return !this.equippedBag.isEmpty() && this.equippedBag.getItem() instanceof ThermoBagItem;
    }

    public void copyFrom(ThermoBagCapability other) {
        this.equippedBag = other.equippedBag.isEmpty() ? ItemStack.EMPTY : other.equippedBag.copy();
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        if (!this.equippedBag.isEmpty()) {
            tag.put(TAG_BAG, this.equippedBag.save(new CompoundTag()));
        }
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        if (tag != null && tag.contains(TAG_BAG, Tag.TAG_COMPOUND)) {
            this.equippedBag = ItemStack.of(tag.getCompound(TAG_BAG));
            if (!this.equippedBag.isEmpty() && !(this.equippedBag.getItem() instanceof ThermoBagItem)) {
                this.equippedBag = ItemStack.EMPTY;
            }
        } else {
            this.equippedBag = ItemStack.EMPTY;
        }
    }
}
