package com.courier.thermobag.menu;

import com.courier.thermobag.bag.ThermoBagData;
import com.courier.thermobag.bag.ThermoBagInventory;
import com.courier.thermobag.bag.VillagerOrder;
import com.courier.thermobag.bag.VillagerOrderManager;
import com.courier.thermobag.capability.CapabilityEvents;
import com.courier.thermobag.capability.ThermoBagCapability;
import com.courier.thermobag.item.ThermoBagItem;
import com.courier.thermobag.network.NetworkHandler;
import com.courier.thermobag.network.packet.S2COrderSyncPacket;
import com.courier.thermobag.registry.ModMenus;
import com.courier.thermobag.sound.BagSounds;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ThermoBagMenu extends AbstractContainerMenu {
    public static final int BAG_SLOTS = 6;
    private static final int PLAYER_START = BAG_SLOTS;
    private static final int PLAYER_END = BAG_SLOTS + 36;

    /**
     * One randomly chosen resource from this list is taken when an order is
     * cancelled. If the player has none of them, cancellation is refused.
     */
    private static final List<Item> CANCEL_RESOURCES =
            List.of(Items.EMERALD, Items.DIAMOND, Items.GOLD_INGOT);

    /**
     * Where the opened bag currently lives. A bag in the hand is never moved into the
     * capability just to open its UI, which removes the old equip/unequip duplication path.
     */
    public enum Source {
        HELD,
        EQUIPPED
    }

    private final Container bagContainer;
    @Nullable
    private final ThermoBagInventory bagInventory;
    @Nullable
    private final ServerPlayer owner;
    private final UUID bagId;
    @Nullable
    private final UUID villagerId;
    @Nullable
    private final String villagerName;
    private final int colorIndex;
    private final Source source;
    private final InteractionHand sourceHand;
    private final boolean hasEquippedBag;
    private final List<VillagerOrder> clientOrders = new ArrayList<>();

    /**
     * Server-side constructor.
     */
    public ThermoBagMenu(int containerId, Inventory playerInventory, ItemStack bag, UUID bagId,
                         @Nullable UUID villagerId, @Nullable String villagerName,
                         Source source, InteractionHand sourceHand) {
        super(ModMenus.THERMO_BAG.get(), containerId);
        ItemStack liveBag = bag;
        if (source == Source.HELD) {
            ItemStack held = playerInventory.player.getItemInHand(sourceHand);
            if (held.getItem() instanceof ThermoBagItem) {
                liveBag = held;
            }
        } else {
            ThermoBagCapability capability = CapabilityEvents.get(playerInventory.player);
            if (capability != null && !capability.getEquippedBag().isEmpty()) {
                liveBag = capability.getEquippedBag();
            }
        }
        this.bagInventory = new ThermoBagInventory(liveBag);
        this.bagContainer = this.bagInventory;
        this.owner = playerInventory.player instanceof ServerPlayer serverPlayer ? serverPlayer : null;
        this.bagId = bagId;
        this.villagerId = villagerId;
        this.villagerName = villagerName;
        this.colorIndex = ThermoBagItem.colorIndex(bag);
        this.source = source;
        this.sourceHand = sourceHand;
        ThermoBagCapability currentCapability = CapabilityEvents.get(playerInventory.player);
        this.hasEquippedBag = currentCapability != null
                && !currentCapability.getEquippedBag().isEmpty();
        this.initOrders();
        this.addSlots(playerInventory);
    }

    /**
     * Client-side constructor. Orders are sent together with the open-screen packet.
     */
    public ThermoBagMenu(int containerId, Inventory playerInventory, FriendlyByteBuf buffer) {
        super(ModMenus.THERMO_BAG.get(), containerId);
        this.bagInventory = null;
        this.bagContainer = new SimpleContainer(BAG_SLOTS);
        this.owner = null;
        this.bagId = buffer.readUUID();
        boolean hasVillager = buffer.readBoolean();
        this.villagerId = hasVillager ? buffer.readUUID() : null;
        this.villagerName = hasVillager ? buffer.readUtf(128) : null;
        this.colorIndex = buffer.readByte() & 255;
        this.source = buffer.readBoolean() ? Source.EQUIPPED : Source.HELD;
        this.sourceHand = buffer.readBoolean() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        this.hasEquippedBag = buffer.readBoolean();
        this.initOrders();
        int orderCount = buffer.readByte() & 255;
        for (int i = 0; i < orderCount; i++) {
            VillagerOrder order = VillagerOrder.read(buffer);
            if (order != null && order.getSlot() >= 0 && order.getSlot() < BAG_SLOTS) {
                this.clientOrders.set(order.getSlot(), order);
            }
        }
        this.addSlots(playerInventory);
    }

    private void initOrders() {
        for (int i = 0; i < BAG_SLOTS; i++) {
            this.clientOrders.add(null);
        }
    }

    private void addSlots(Inventory playerInventory) {
        for (int row = 0; row < 2; row++) {
            for (int column = 0; column < 3; column++) {
                int index = row * 3 + column;
                this.addSlot(new ThermoBagSlot(this, this.bagContainer, index,
                        62 + column * 18, 18 + row * 18));
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9,
                        8 + column * 18, 118 + row * 18));
            }
        }

        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 176));
        }
    }

    public int getColorIndex() {
        return this.colorIndex;
    }

    public String getColorNameKey() {
        return ThermoBagItem.colorFromIndex(this.colorIndex).getTranslationKey();
    }

    public UUID getBagId() {
        return this.bagId;
    }

    @Nullable
    public UUID getVillagerId() {
        return this.villagerId;
    }

    @Nullable
    public String getVillagerName() {
        return this.villagerName;
    }

    @Nullable
    public ThermoBagInventory getBagInventory() {
        return this.bagInventory;
    }

    public boolean isServerSide() {
        return this.bagInventory != null;
    }

    public boolean isEquippedSource() {
        return this.source == Source.EQUIPPED;
    }

    public boolean isHeldSource() {
        return this.source == Source.HELD;
    }

    /**
     * True when the player currently has a bag on the back, even if the menu was
     * opened from a different (held) bag. The "take off" button uses this.
     */
    public boolean hasEquippedBag() {
        return this.hasEquippedBag;
    }

    /**
     * Re-resolves the physical source stack on the server. The bag must still be the
     * same item in the same hand (or still equipped) for the menu to keep working.
     */
    private boolean isSourceValid(Player player) {
        if (this.bagInventory == null) {
            return true;
        }
        if (this.source == Source.HELD) {
            ItemStack held = player.getItemInHand(this.sourceHand);
            return held.getItem() instanceof ThermoBagItem
                    && ThermoBagData.getBagId(held).map(id -> id.equals(this.bagId)).orElse(false);
        }
        ThermoBagCapability capability = CapabilityEvents.get(player);
        if (capability == null || capability.getEquippedBag().isEmpty()) {
            return false;
        }
        return ThermoBagData.getBagId(capability.getEquippedBag())
                .map(id -> id.equals(this.bagId))
                .orElse(false);
    }

    @Nullable
    public VillagerOrder getOrder(int slot) {
        if (slot < 0 || slot >= BAG_SLOTS) {
            return null;
        }
        if (this.bagInventory != null) {
            return this.bagInventory.getOrder(slot);
        }
        return this.clientOrders.get(slot);
    }

    public int getCollected(int slot) {
        VillagerOrder order = this.getOrder(slot);
        if (order == null) {
            return 0;
        }
        int collected = 0;
        for (int i = 0; i < BAG_SLOTS; i++) {
            ItemStack stack = this.slots.get(i).getItem();
            if (order.matches(stack)) {
                collected += stack.getCount();
            }
        }
        return Math.min(collected, order.getRequired());
    }

    public List<VillagerOrder> getOrders() {
        if (this.bagInventory != null) {
            return this.bagInventory.getOrders();
        }
        List<VillagerOrder> result = new ArrayList<>();
        for (VillagerOrder order : this.clientOrders) {
            if (order != null) {
                result.add(order);
            }
        }
        return result;
    }

    public void setClientOrders(List<VillagerOrder> orders) {
        for (int i = 0; i < BAG_SLOTS; i++) {
            this.clientOrders.set(i, null);
        }
        for (VillagerOrder order : orders) {
            if (order.getSlot() >= 0 && order.getSlot() < BAG_SLOTS) {
                this.clientOrders.set(order.getSlot(), order);
            }
        }
    }

    public boolean hasVillagerContext() {
        return this.villagerId != null;
    }

    public boolean hasReadyOrdersForVillager() {
        if (this.villagerId == null) {
            return false;
        }
        for (int i = 0; i < BAG_SLOTS; i++) {
            VillagerOrder order = this.getOrder(i);
            if (order != null && this.villagerId.equals(order.getVillagerId())
                    && this.getCollected(i) >= order.getRequired()) {
                return true;
            }
        }
        return false;
    }

    public void onBagChanged() {
        if (this.bagInventory != null) {
            this.bagInventory.markSyncDirty();
        }
    }

    /**
     * Reloads the server-side inventory snapshot after an external change such
     * as a villager death, then pushes the new order list and slots to the client.
     */
    public void refreshFromBag() {
        if (this.bagInventory == null) {
            return;
        }
        this.bagInventory.reload();
        this.sendOrderSync();
        this.broadcastFullState();
    }

    public void submitOrders(ServerPlayer player) {
        if (this.bagInventory == null) {
            return;
        }
        if (!this.isSourceValid(player)) {
            return;
        }
        Villager villager = this.resolveVillager(player);
        if (villager == null) {
            return;
        }

        int submitted = VillagerOrderManager.submitReadyOrders(player, villager, this.bagInventory);
        if (submitted == 0) {
            player.displayClientMessage(Component.translatable("message.thermobag.nothing_ready"), true);
            return;
        }

        // Deliberately no automatic order generation here. The screen is closed
        // so a new order can only be requested after interacting with a villager
        // again and explicitly pressing the "Взять заказ" button.
        this.bagInventory.save();
        this.sendOrderSync();
        // Force the bag slot contents to the client so delivered items disappear
        // immediately instead of waiting for/counting on the next tick diff.
        this.broadcastFullState();
        this.broadcastChanges();
        player.closeContainer();
    }

    /**
     * Explicitly takes a new order from the villager this screen was opened from.
     */
    public void takeOrder(ServerPlayer player) {
        if (this.bagInventory == null) {
            return;
        }
        if (!this.isSourceValid(player)) {
            return;
        }
        Villager villager = this.resolveVillager(player);
        if (villager == null) {
            return;
        }
        if (!this.bagInventory.getOrders().isEmpty()) {
            player.displayClientMessage(Component.translatable("message.thermobag.order_in_progress"), true);
            return;
        }

        int generated = VillagerOrderManager.generateOrders(player, villager, this.bagInventory,
                player.getRandom());
        if (generated == 0) {
            player.displayClientMessage(Component.translatable("message.thermobag.no_free_slots"), true);
            return;
        }

        this.sendOrderSync();
        this.broadcastFullState();
        this.broadcastChanges();
        player.displayClientMessage(
                Component.translatable("message.thermobag.orders_generated", generated), true);
    }

    /**
     * Cancels every active order after taking one valuable resource from the
     * player. Items already collected inside the bag are deliberately kept.
     */
    public void cancelOrder(ServerPlayer player) {
        if (this.bagInventory == null) {
            return;
        }
        if (!this.isSourceValid(player)) {
            return;
        }
        if (this.bagInventory.getOrders().isEmpty()) {
            return;
        }

        Item taken = this.takeCancelResource(player);
        if (taken == null) {
            player.displayClientMessage(Component.translatable("message.thermobag.cancel_no_resources"),
                    true);
            return;
        }

        this.bagInventory.clearOrders();
        this.sendOrderSync();
        this.broadcastFullState();
        this.broadcastChanges();
        player.inventoryMenu.broadcastChanges();
        player.displayClientMessage(Component.translatable("message.thermobag.cancelled",
                taken.getDescription()), true);
    }

    @Nullable
    private Villager resolveVillager(ServerPlayer player) {
        if (this.villagerId == null) {
            return null;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return null;
        }
        Entity entity = level.getEntity(this.villagerId);
        if (!(entity instanceof Villager villager) || villager.isDeadOrDying()) {
            player.displayClientMessage(Component.translatable("message.thermobag.wrong_villager"), true);
            return null;
        }
        if (player.distanceToSqr(villager) > 64.0D) {
            player.displayClientMessage(Component.translatable("message.thermobag.too_far"), true);
            return null;
        }
        return villager;
    }

    @Nullable
    private Item takeCancelResource(ServerPlayer player) {
        List<Item> available = new ArrayList<>();
        for (Item item : CANCEL_RESOURCES) {
            if (this.countResource(player, item) > 0) {
                available.add(item);
            }
        }
        if (available.isEmpty()) {
            return null;
        }

        Item chosen = available.get(player.getRandom().nextInt(available.size()));
        this.removeOneResource(player, chosen);
        return chosen;
    }

    private int countResource(ServerPlayer player, Item item) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) {
                count += stack.getCount();
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(item)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private void removeOneResource(ServerPlayer player, Item item) {
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (stack.is(item)) {
                stack.shrink(1);
                if (stack.isEmpty()) {
                    player.getInventory().items.set(i, ItemStack.EMPTY);
                }
                player.inventoryMenu.broadcastChanges();
                return;
            }
        }
        for (int i = 0; i < player.getInventory().offhand.size(); i++) {
            ItemStack stack = player.getInventory().offhand.get(i);
            if (stack.is(item)) {
                stack.shrink(1);
                if (stack.isEmpty()) {
                    player.getInventory().offhand.set(i, ItemStack.EMPTY);
                }
                player.inventoryMenu.broadcastChanges();
                return;
            }
        }
    }

    private void sendOrderSync() {
        if (this.owner != null) {
            NetworkHandler.sendToPlayer(this.owner,
                    new S2COrderSyncPacket(this.containerId, this.getOrders()));
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (this.bagInventory != null && this.bagInventory.consumeSyncDirty()) {
            this.sendOrderSync();
        }
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (clickType == ClickType.PICKUP
                && (button == 0 || button == 1) && slotId >= 0 && slotId < BAG_SLOTS) {
            VillagerOrder order = this.getOrder(slotId);
            ItemStack carried = this.getCarried();
            if (order != null && !carried.isEmpty() && order.matches(carried)) {
                int space = order.getRequired() - this.getCollected(slotId);
                if (space > 0) {
                    Slot slot = this.slots.get(slotId);
                    ItemStack current = slot.getItem();
                    int amount = button == 0 ? Math.min(space, carried.getCount()) : 1;
                    ItemStack placed = current.isEmpty() ? carried.copyWithCount(amount) : current.copy();
                    if (!current.isEmpty()) {
                        placed.grow(amount);
                    }
                    slot.set(placed);

                    ItemStack remainder = carried.copy();
                    remainder.shrink(amount);
                    this.setCarried(remainder.isEmpty() ? ItemStack.EMPTY : remainder);
                    return;
                }
            }
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return result;
        }
        ItemStack stack = slot.getItem();
        result = stack.copy();

        if (index < BAG_SLOTS) {
            if (!this.moveItemStackTo(stack, PLAYER_START, PLAYER_END, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            boolean moved = false;
            for (int i = 0; i < BAG_SLOTS && !stack.isEmpty(); i++) {
                if (this.moveToBagSlot(stack, i)) {
                    moved = true;
                }
            }
            if (!stack.isEmpty()) {
                if (index < PLAYER_START + 27) {
                    moved |= this.moveItemStackTo(stack, PLAYER_START + 27, PLAYER_END, false);
                } else {
                    moved |= this.moveItemStackTo(stack, PLAYER_START, PLAYER_START + 27, false);
                }
            }
            if (!moved) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return result;
    }

    private boolean moveToBagSlot(ItemStack stack, int slot) {
        if (stack.isEmpty() || stack.getItem() instanceof ThermoBagItem) {
            return false;
        }
        VillagerOrder order = this.getOrder(slot);
        ItemStack current = this.bagContainer.getItem(slot);

        if (order != null) {
            if (!order.matches(stack)) {
                return false;
            }
            if (!current.isEmpty() && !order.matches(current)) {
                return false;
            }
            int space = order.getRequired() - current.getCount();
            if (space <= 0) {
                return false;
            }
            int amount = Math.min(space, stack.getCount());
            if (current.isEmpty()) {
                ItemStack copy = stack.copy();
                copy.setCount(amount);
                this.bagContainer.setItem(slot, copy);
            } else {
                current.grow(amount);
                this.bagContainer.setItem(slot, current);
            }
            stack.shrink(amount);
            return true;
        }

        if (current.isEmpty()) {
            ItemStack copy = stack.copy();
            this.bagContainer.setItem(slot, copy);
            stack.setCount(0);
            return true;
        }

        if (ItemStack.isSameItemSameTags(current, stack)) {
            int max = Math.min(64, current.getMaxStackSize());
            int space = max - current.getCount();
            if (space <= 0) {
                return false;
            }
            int amount = Math.min(space, stack.getCount());
            current.grow(amount);
            this.bagContainer.setItem(slot, current);
            stack.shrink(amount);
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        if (this.bagInventory == null) {
            return true;
        }
        if (!player.isAlive()) {
            return false;
        }
        return this.isSourceValid(player);
    }

    @Override
    public void removed(Player player) {
        if (this.bagInventory != null) {
            this.bagInventory.save();
            BagSounds.playClose(player);
        }
        super.removed(player);
    }

    public static void open(ServerPlayer player, ItemStack bag, @Nullable UUID villagerId,
                            @Nullable String villagerName, Source source, InteractionHand sourceHand) {
        ThermoBagInventory inventory = new ThermoBagInventory(bag);
        UUID bagId = inventory.getBagId();
        int color = ThermoBagItem.colorIndex(bag);
        List<VillagerOrder> orders = inventory.getOrders();
        ThermoBagCapability capability = CapabilityEvents.get(player);
        boolean hasEquippedBag = capability != null && !capability.getEquippedBag().isEmpty();

        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                (containerId, playerInventory, p) -> new ThermoBagMenu(containerId, playerInventory,
                        bag, bagId, villagerId, villagerName, source, sourceHand),
                Component.translatable("container.thermobag.thermo_bag")
        ), buffer -> {
            buffer.writeUUID(bagId);
            buffer.writeBoolean(villagerId != null);
            if (villagerId != null) {
                buffer.writeUUID(villagerId);
                buffer.writeUtf(villagerName == null ? "" : villagerName, 128);
            }
            buffer.writeByte(color);
            buffer.writeBoolean(source == Source.EQUIPPED);
            buffer.writeBoolean(sourceHand == InteractionHand.OFF_HAND);
            buffer.writeBoolean(hasEquippedBag);
            buffer.writeByte(orders.size());
            for (VillagerOrder order : orders) {
                order.write(buffer);
            }
        });
    }
}
