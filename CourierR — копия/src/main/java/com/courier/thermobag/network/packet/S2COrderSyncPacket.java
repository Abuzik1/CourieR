package com.courier.thermobag.network.packet;

import com.courier.thermobag.bag.VillagerOrder;
import com.courier.thermobag.menu.ThermoBagMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.DistExecutor;

import java.util.ArrayList;
import java.util.List;

public class S2COrderSyncPacket {
    private final int containerId;
    private final List<VillagerOrder> orders;

    public S2COrderSyncPacket(int containerId, List<VillagerOrder> orders) {
        this.containerId = containerId;
        this.orders = orders;
    }

    public S2COrderSyncPacket(FriendlyByteBuf buffer) {
        this.containerId = buffer.readVarInt();
        int size = buffer.readByte() & 255;
        this.orders = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            VillagerOrder order = VillagerOrder.read(buffer);
            if (order != null) {
                this.orders.add(order);
            }
        }
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.containerId);
        buffer.writeByte(this.orders.size());
        for (VillagerOrder order : this.orders) {
            order.write(buffer);
        }
    }

    public void handle() {
        DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null
                    && minecraft.player.containerMenu instanceof ThermoBagMenu menu
                    && menu.containerId == this.containerId) {
                menu.setClientOrders(this.orders);
            }
        });
    }
}
