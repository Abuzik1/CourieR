package com.courier.thermobag.network.packet;

import com.courier.thermobag.client.ClientBagData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.DistExecutor;

import java.util.UUID;

public class S2CSyncBagPacket {
    private final UUID playerId;
    private final ItemStack bag;

    public S2CSyncBagPacket(UUID playerId, ItemStack bag) {
        this.playerId = playerId;
        this.bag = bag == null ? ItemStack.EMPTY : bag.copy();
    }

    public S2CSyncBagPacket(FriendlyByteBuf buffer) {
        this.playerId = buffer.readUUID();
        this.bag = buffer.readItem();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUUID(this.playerId);
        buffer.writeItem(this.bag);
    }

    public void handle() {
        DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> ClientBagData.set(this.playerId, this.bag));
    }
}
