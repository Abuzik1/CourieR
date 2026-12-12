package com.courier.thermobag.menu;

import com.courier.thermobag.bag.VillagerOrder;
import com.courier.thermobag.item.ThermoBagItem;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ThermoBagSlot extends Slot {
    private final ThermoBagMenu menu;

    public ThermoBagSlot(ThermoBagMenu menu, Container container, int slot, int x, int y) {
        super(container, slot, x, y);
        this.menu = menu;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        if (stack.isEmpty() || stack.getItem() instanceof ThermoBagItem) {
            return false;
        }
        VillagerOrder order = this.menu.getOrder(this.getContainerSlot());
        if (order == null) {
            return true;
        }
        if (!order.matches(stack)) {
            return false;
        }
        int current = this.getItem().getCount();
        return current + stack.getCount() <= order.getRequired();
    }

    @Override
    public int getMaxStackSize() {
        VillagerOrder order = this.menu.getOrder(this.getContainerSlot());
        return order == null ? 64 : Math.min(64, order.getRequired());
    }

    @Override
    public void setChanged() {
        super.setChanged();
        this.menu.onBagChanged();
    }

    @Override
    public void onTake(Player player, ItemStack stack) {
        super.onTake(player, stack);
        this.menu.onBagChanged();
    }
}
