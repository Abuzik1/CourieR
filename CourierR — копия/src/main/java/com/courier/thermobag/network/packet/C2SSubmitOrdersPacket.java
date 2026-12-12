package com.courier.thermobag.network.packet;

import com.courier.thermobag.menu.ThermoBagMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public class C2SSubmitOrdersPacket {
    private final int containerId;

    public C2SSubmitOrdersPacket(int containerId) {
        this.containerId = containerId;
    }

    public C2SSubmitOrdersPacket(FriendlyByteBuf buffer) {
        this.containerId = buffer.readVarInt();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.containerId);
    }

    public void handle(@Nullable ServerPlayer player) {
        if (player == null) {
            return;
        }
        if (player.containerMenu instanceof ThermoBagMenu menu && menu.containerId == this.containerId) {
            menu.submitOrders(player);
        }
    }
}
