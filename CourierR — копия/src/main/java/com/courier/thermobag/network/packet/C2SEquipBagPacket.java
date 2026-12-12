package com.courier.thermobag.network.packet;

import com.courier.thermobag.item.BagEquipHelper;
import com.courier.thermobag.item.ThermoBagItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class C2SEquipBagPacket {
    public C2SEquipBagPacket() {
    }

    public C2SEquipBagPacket(FriendlyByteBuf buffer) {
    }

    public void encode(FriendlyByteBuf buffer) {
    }

    public void handle(@Nullable ServerPlayer player) {
        if (player == null || player.isSpectator() || !player.isAlive()) {
            return;
        }
        if (player.containerMenu != player.inventoryMenu) {
            return;
        }

        ItemStack carried = player.containerMenu.getCarried();
        if (!(carried.getItem() instanceof ThermoBagItem)) {
            return;
        }

        ItemStack bag = carried.split(1);
        if (!BagEquipHelper.equip(player, bag)) {
            // Put the bag back on the cursor if equipping was not possible.
            carried.grow(1);
            player.containerMenu.setCarried(carried);
        } else {
            player.containerMenu.setCarried(carried);
        }
        player.containerMenu.broadcastChanges();
    }
}
