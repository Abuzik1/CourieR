package com.courier.thermobag.bag;

import com.courier.thermobag.ThermoBagMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class VillagerOrder {
    private final UUID orderId;
    private final Item item;
    private final int required;
    private final UUID villagerId;
    private final String villagerName;
    private final int reward;
    private int collected;
    private OrderStatus status;
    private int slot;

    public VillagerOrder(UUID orderId, Item item, int required, UUID villagerId, String villagerName,
                         int reward, int slot) {
        this.orderId = orderId;
        this.item = item;
        this.required = Math.max(1, required);
        this.villagerId = villagerId;
        this.villagerName = villagerName == null ? "" : villagerName;
        this.reward = Mth.clamp(reward, 1, 5);
        this.slot = slot;
        this.collected = 0;
        this.status = OrderStatus.ACTIVE;
    }

    public UUID getOrderId() {
        return this.orderId;
    }

    public Item getItem() {
        return this.item;
    }

    public ItemStack getItemStack() {
        return new ItemStack(this.item);
    }

    public int getRequired() {
        return this.required;
    }

    public UUID getVillagerId() {
        return this.villagerId;
    }

    public String getVillagerName() {
        return this.villagerName;
    }

    public int getReward() {
        return this.reward;
    }

    public int getCollected() {
        return this.collected;
    }

    public int getRemaining() {
        return Math.max(0, this.required - this.collected);
    }

    public OrderStatus getStatus() {
        return this.status;
    }

    public int getSlot() {
        return this.slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    public void setCollected(int collected) {
        this.collected = Mth.clamp(collected, 0, this.required);
        this.status = this.collected >= this.required ? OrderStatus.READY : OrderStatus.ACTIVE;
    }

    public void markCompleted() {
        this.status = OrderStatus.COMPLETED;
    }

    public boolean isReady() {
        return this.collected >= this.required;
    }

    public boolean matches(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == this.item;
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("OrderId", this.orderId);
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(this.item);
        tag.putString("Item", key == null ? "minecraft:air" : key.toString());
        tag.putInt("Required", this.required);
        tag.putUUID("VillagerId", this.villagerId);
        tag.putString("VillagerName", this.villagerName);
        tag.putInt("Reward", this.reward);
        tag.putInt("Collected", this.collected);
        tag.putString("Status", this.status.name());
        tag.putInt("Slot", this.slot);
        return tag;
    }

    @Nullable
    public static VillagerOrder fromTag(CompoundTag tag) {
        if (!tag.contains("OrderId") || !tag.contains("Item")) {
            return null;
        }
        ResourceLocation key = ResourceLocation.tryParse(tag.getString("Item"));
        if (key == null) {
            return null;
        }
        Item item = ForgeRegistries.ITEMS.getValue(key);
        if (item == null) {
            return null;
        }
        try {
            UUID orderId = tag.getUUID("OrderId");
            UUID villagerId = tag.getUUID("VillagerId");
            int required = Math.max(1, tag.getInt("Required"));
            int reward = Mth.clamp(tag.getInt("Reward"), 1, 5);
            int slot = tag.getInt("Slot");
            VillagerOrder order = new VillagerOrder(orderId, item, required, villagerId,
                    tag.getString("VillagerName"), reward, slot);
            order.setCollected(tag.getInt("Collected"));
            try {
                order.status = OrderStatus.valueOf(tag.getString("Status"));
            } catch (IllegalArgumentException ignored) {
                order.status = order.isReady() ? OrderStatus.READY : OrderStatus.ACTIVE;
            }
            return order;
        } catch (RuntimeException exception) {
            ThermoBagMod.LOGGER.warn("Could not read villager order", exception);
            return null;
        }
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(this.orderId);
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(this.item);
        buffer.writeResourceLocation(key == null ? new ResourceLocation("minecraft", "air") : key);
        buffer.writeVarInt(this.required);
        buffer.writeUUID(this.villagerId);
        buffer.writeUtf(this.villagerName, 128);
        buffer.writeVarInt(this.reward);
        buffer.writeVarInt(this.collected);
        buffer.writeUtf(this.status.name(), 16);
        buffer.writeByte(this.slot);
    }

    @Nullable
    public static VillagerOrder read(FriendlyByteBuf buffer) {
        UUID orderId = buffer.readUUID();
        ResourceLocation key = buffer.readResourceLocation();
        Item item = ForgeRegistries.ITEMS.getValue(key);
        int required = buffer.readVarInt();
        UUID villagerId = buffer.readUUID();
        String villagerName = buffer.readUtf(128);
        int reward = buffer.readVarInt();
        int collected = buffer.readVarInt();
        String statusName = buffer.readUtf(16);
        int slot = buffer.readByte();
        if (item == null) {
            return null;
        }
        VillagerOrder order = new VillagerOrder(orderId, item, required, villagerId, villagerName, reward, slot);
        order.setCollected(collected);
        try {
            order.status = OrderStatus.valueOf(statusName);
        } catch (IllegalArgumentException ignored) {
            order.status = order.isReady() ? OrderStatus.READY : OrderStatus.ACTIVE;
        }
        return order;
    }
}
