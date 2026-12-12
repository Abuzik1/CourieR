package com.courier.thermobag.bag;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ThermoBagInventory implements Container {
    public static final int SIZE = 6;

    private static final String TAG_ITEMS = "Items";
    private static final String TAG_ORDERS = "Orders";
    private static final String TAG_SLOT = "Slot";
    private static final String TAG_ITEM = "Item";

    private final ItemStack bagStack;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private final VillagerOrder[] orders = new VillagerOrder[SIZE];
    private final UUID bagId;
    private boolean syncDirty;

    public ThermoBagInventory(ItemStack bagStack) {
        this.bagStack = bagStack;
        this.bagId = ThermoBagData.getOrCreateBagId(bagStack);
        this.load(ThermoBagData.getData(bagStack));
    }

    public ItemStack getBagStack() {
        return this.bagStack;
    }

    public UUID getBagId() {
        return this.bagId;
    }

    private void load(CompoundTag data) {
        ListTag itemList = data.getList(TAG_ITEMS, Tag.TAG_COMPOUND);
        for (int i = 0; i < itemList.size(); i++) {
            CompoundTag entry = itemList.getCompound(i);
            int slot = entry.getByte(TAG_SLOT) & 255;
            if (slot >= 0 && slot < SIZE && entry.contains(TAG_ITEM, Tag.TAG_COMPOUND)) {
                this.items.set(slot, ItemStack.of(entry.getCompound(TAG_ITEM)));
            }
        }

        ListTag orderList = data.getList(TAG_ORDERS, Tag.TAG_COMPOUND);
        for (int i = 0; i < orderList.size(); i++) {
            VillagerOrder order = VillagerOrder.fromTag(orderList.getCompound(i));
            if (order != null) {
                int slot = order.getSlot();
                if (slot >= 0 && slot < SIZE) {
                    ItemStack existing = this.items.get(slot);
                    if (existing.isEmpty() || order.matches(existing)) {
                        this.orders[slot] = order;
                    }
                }
            }
        }

        this.refreshCollected();
    }

    public void save() {
        if (this.bagStack.isEmpty()) {
            return;
        }

        CompoundTag data = ThermoBagData.getData(this.bagStack);

        ListTag itemList = new ListTag();
        for (int i = 0; i < SIZE; i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()) {
                CompoundTag entry = new CompoundTag();
                entry.putByte(TAG_SLOT, (byte) i);
                entry.put(TAG_ITEM, stack.save(new CompoundTag()));
                itemList.add(entry);
            }
        }
        data.put(TAG_ITEMS, itemList);

        ListTag orderList = new ListTag();
        for (VillagerOrder order : this.orders) {
            if (order != null) {
                orderList.add(order.toTag());
            }
        }
        data.put(TAG_ORDERS, orderList);

        this.bagStack.getOrCreateTag().put(ThermoBagData.TAG_DATA, data);
        this.syncDirty = true;
    }

    public boolean isSyncDirty() {
        return this.syncDirty;
    }

    public boolean consumeSyncDirty() {
        boolean dirty = this.syncDirty;
        this.syncDirty = false;
        return dirty;
    }

    public void markSyncDirty() {
        this.syncDirty = true;
    }

    public void refreshCollected() {
        for (int i = 0; i < SIZE; i++) {
            VillagerOrder order = this.orders[i];
            if (order == null) {
                continue;
            }
            order.setCollected(this.countMatching(order));
        }
    }

    /**
     * Counts matching items in every bag slot, not only in the order's own
     * slot. A player may put the requested item into any of the six slots.
     */
    public int countMatching(VillagerOrder order) {
        int count = 0;
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty() && order.matches(stack)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    @Nullable
    public VillagerOrder getOrder(int slot) {
        if (slot < 0 || slot >= SIZE) {
            return null;
        }
        return this.orders[slot];
    }

    public List<VillagerOrder> getOrders() {
        List<VillagerOrder> result = new ArrayList<>();
        for (VillagerOrder order : this.orders) {
            if (order != null) {
                result.add(order);
            }
        }
        return result;
    }

    public boolean setOrder(int slot, VillagerOrder order) {
        if (slot < 0 || slot >= SIZE || order == null) {
            return false;
        }
        if (this.orders[slot] != null || !this.items.get(slot).isEmpty()) {
            return false;
        }
        order.setSlot(slot);
        this.orders[slot] = order;
        this.refreshCollected();
        this.save();
        return true;
    }

    public void removeOrder(int slot) {
        if (slot >= 0 && slot < SIZE) {
            this.orders[slot] = null;
            this.save();
        }
    }

    /**
     * Delivers one completed order. The required items are taken from any
     * matching bag slots, so collected items do not have to sit in the slot the
     * order was created in.
     */
    public boolean deliverOrder(int slot) {
        VillagerOrder order = this.getOrder(slot);
        if (order == null || this.countMatching(order) < order.getRequired()) {
            return false;
        }

        int remaining = order.getRequired();
        for (int i = 0; i < SIZE && remaining > 0; i++) {
            ItemStack stack = this.items.get(i);
            if (stack.isEmpty() || !order.matches(stack)) {
                continue;
            }
            int take = Math.min(remaining, stack.getCount());
            ItemStack leftover = stack.copy();
            leftover.shrink(take);
            this.items.set(i, leftover.isEmpty() ? ItemStack.EMPTY : leftover);
            remaining -= take;
        }

        this.orders[slot] = null;
        this.refreshCollected();
        this.save();
        return true;
    }

    /**
     * Removes every order but keeps the collected items. Used when the player
     * dies: the bag drops with its contents, while the old orders are reset.
     */
    public boolean clearOrders() {
        boolean changed = false;
        for (int i = 0; i < SIZE; i++) {
            if (this.orders[i] != null) {
                this.orders[i] = null;
                changed = true;
            }
        }
        if (changed) {
            this.refreshCollected();
            this.save();
        }
        return changed;
    }

    private void clearMatchingItems(VillagerOrder order) {
        for (int i = 0; i < SIZE; i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty() && order.matches(stack)) {
                this.items.set(i, ItemStack.EMPTY);
            }
        }
    }

    /**
     * Removes all orders that were given by the supplied villager. Called when
     * that villager dies, so its orders disappear from every online player's bag.
     */
    public boolean removeOrdersFrom(UUID villagerId) {
        boolean changed = false;
        for (int i = 0; i < SIZE; i++) {
            VillagerOrder order = this.orders[i];
            if (order != null && order.getVillagerId().equals(villagerId)) {
                this.orders[i] = null;
                this.clearMatchingItems(order);
                changed = true;
            }
        }
        if (changed) {
            this.refreshCollected();
            this.save();
        }
        return changed;
    }

    /**
     * Re-reads items and orders from the backing bag stack. An open menu holds
     * its own inventory snapshot, so it has to be refreshed after an external
     * cleanup (for example a villager death).
     */
    public void reload() {
        for (int i = 0; i < SIZE; i++) {
            this.items.set(i, ItemStack.EMPTY);
            this.orders[i] = null;
        }
        this.load(ThermoBagData.getData(this.bagStack));
        this.syncDirty = true;
    }

    public boolean isSlotFree(int slot) {
        return slot >= 0 && slot < SIZE && this.orders[slot] == null && this.items.get(slot).isEmpty();
    }

    public int getFreeSlotCount() {
        int count = 0;
        for (int i = 0; i < SIZE; i++) {
            if (this.isSlotFree(i)) {
                count++;
            }
        }
        return count;
    }

    public boolean hasOrdersFrom(UUID villagerId) {
        for (VillagerOrder order : this.orders) {
            if (order != null && order.getVillagerId().equals(villagerId)) {
                return true;
            }
        }
        return false;
    }

    public int countReadyOrdersFrom(UUID villagerId) {
        int count = 0;
        for (VillagerOrder order : this.orders) {
            if (order != null && order.getVillagerId().equals(villagerId) && order.isReady()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < SIZE ? this.items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = ContainerHelper.removeItem(this.items, slot, amount);
        if (!removed.isEmpty()) {
            this.setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= SIZE) {
            return;
        }
        VillagerOrder order = this.orders[slot];
        if (order != null) {
            if (!stack.isEmpty() && !order.matches(stack)) {
                return;
            }
            if (stack.getCount() > order.getRequired()) {
                return;
            }
        }
        this.items.set(slot, stack);
        this.setChanged();
    }

    @Override
    public void setChanged() {
        this.refreshCollected();
        this.save();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < SIZE; i++) {
            this.items.set(i, ItemStack.EMPTY);
        }
        this.setChanged();
    }
}
