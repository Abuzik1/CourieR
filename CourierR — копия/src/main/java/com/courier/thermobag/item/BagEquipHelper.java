package com.courier.thermobag.item;

import com.courier.thermobag.capability.CapabilityEvents;
import com.courier.thermobag.capability.ThermoBagCapability;
import com.courier.thermobag.network.NetworkHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

/**
 * Shared equip logic. Previously every entry point refused to equip a second bag,
 * which made the bag on the back look like it "always has the same colour": trying
 * a red or yellow bag silently failed while the old bag stayed equipped.
 */
public final class BagEquipHelper {
    private BagEquipHelper() {
    }

    /**
     * Equips the given bag, returning the previously worn bag to the player.
     *
     * @return true when the bag was put on and the source stack may be consumed
     */
    public static boolean equip(ServerPlayer player, ItemStack bag) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return false;
        }
        if (bag.isEmpty() || !(bag.getItem() instanceof ThermoBagItem)) {
            return false;
        }

        ThermoBagCapability capability = CapabilityEvents.get(player);
        if (capability == null) {
            return false;
        }

        ItemStack previous = capability.getEquippedBag();
        if (!previous.isEmpty()) {
            ItemStack returned = previous.copy();
            capability.setEquippedBag(ItemStack.EMPTY);
            if (!player.getInventory().add(returned)) {
                player.drop(returned, false);
            }
        }

        ItemStack equipped = bag.copy();
        equipped.setCount(1);
        capability.setEquippedBag(equipped);

        player.inventoryMenu.broadcastChanges();
        NetworkHandler.broadcastEquippedBag(player);

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.8F, 1.1F);
        player.displayClientMessage(Component.translatable("message.thermobag.equipped"), true);
        return true;
    }
}
