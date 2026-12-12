package com.courier.thermobag.network.packet;

import com.courier.thermobag.capability.CapabilityEvents;
import com.courier.thermobag.capability.ThermoBagCapability;
import com.courier.thermobag.menu.ThermoBagMenu;
import com.courier.thermobag.network.NetworkHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class C2SUnequipBagPacket {
    public C2SUnequipBagPacket() {
    }

    public C2SUnequipBagPacket(FriendlyByteBuf buffer) {
    }

    public void encode(FriendlyByteBuf buffer) {
    }

    public void handle(@Nullable ServerPlayer player) {
        if (player == null || player.isSpectator() || !player.isAlive()) {
            return;
        }

        ThermoBagCapability capability = CapabilityEvents.get(player);
        if (capability == null || capability.getEquippedBag().isEmpty()) {
            return;
        }

        if (player.containerMenu instanceof ThermoBagMenu) {
            player.closeContainer();
        }

        ItemStack bag = capability.getEquippedBag();
        capability.setEquippedBag(ItemStack.EMPTY);

        if (!player.getInventory().add(bag)) {
            if (!bag.isEmpty()) {
                player.drop(bag, false);
            }
        }

        player.inventoryMenu.broadcastChanges();
        NetworkHandler.broadcastEquippedBag(player);

        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.8F, 0.9F);
        player.displayClientMessage(Component.translatable("message.thermobag.unequipped"), true);
    }
}
