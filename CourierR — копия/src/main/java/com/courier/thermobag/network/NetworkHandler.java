package com.courier.thermobag.network;

import com.courier.thermobag.ThermoBagMod;
import com.courier.thermobag.capability.CapabilityEvents;
import com.courier.thermobag.capability.ThermoBagCapability;
import com.courier.thermobag.network.packet.C2SCancelOrderPacket;
import com.courier.thermobag.network.packet.C2SEquipBagPacket;
import com.courier.thermobag.network.packet.C2SOpenBagPacket;
import com.courier.thermobag.network.packet.C2SSubmitOrdersPacket;
import com.courier.thermobag.network.packet.C2STakeOrderPacket;
import com.courier.thermobag.network.packet.C2SUnequipBagPacket;
import com.courier.thermobag.network.packet.S2CHighlightVillagerPacket;
import com.courier.thermobag.network.packet.S2COrderSyncPacket;
import com.courier.thermobag.network.packet.S2CSyncBagPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {
    private static final String PROTOCOL_VERSION = "3";
    private static SimpleChannel channel;
    private static int packetId;

    private NetworkHandler() {
    }

    public static void register() {
        channel = NetworkRegistry.newSimpleChannel(
                new ResourceLocation(ThermoBagMod.MODID, "main"),
                () -> PROTOCOL_VERSION,
                PROTOCOL_VERSION::equals,
                PROTOCOL_VERSION::equals
        );
        packetId = 0;

        channel.messageBuilder(C2SOpenBagPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SOpenBagPacket::encode)
                .decoder(C2SOpenBagPacket::new)
                .consumerMainThread((message, context) -> message.handle(context.get().getSender()))
                .add();

        channel.messageBuilder(C2SEquipBagPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SEquipBagPacket::encode)
                .decoder(C2SEquipBagPacket::new)
                .consumerMainThread((message, context) -> message.handle(context.get().getSender()))
                .add();

        channel.messageBuilder(C2SUnequipBagPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SUnequipBagPacket::encode)
                .decoder(C2SUnequipBagPacket::new)
                .consumerMainThread((message, context) -> message.handle(context.get().getSender()))
                .add();

        channel.messageBuilder(C2SSubmitOrdersPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SSubmitOrdersPacket::encode)
                .decoder(C2SSubmitOrdersPacket::new)
                .consumerMainThread((message, context) -> message.handle(context.get().getSender()))
                .add();

        channel.messageBuilder(C2STakeOrderPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2STakeOrderPacket::encode)
                .decoder(C2STakeOrderPacket::new)
                .consumerMainThread((message, context) -> message.handle(context.get().getSender()))
                .add();

        channel.messageBuilder(C2SCancelOrderPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(C2SCancelOrderPacket::encode)
                .decoder(C2SCancelOrderPacket::new)
                .consumerMainThread((message, context) -> message.handle(context.get().getSender()))
                .add();

        channel.messageBuilder(S2CSyncBagPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CSyncBagPacket::encode)
                .decoder(S2CSyncBagPacket::new)
                .consumerMainThread((message, context) -> message.handle())
                .add();

        channel.messageBuilder(S2COrderSyncPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2COrderSyncPacket::encode)
                .decoder(S2COrderSyncPacket::new)
                .consumerMainThread((message, context) -> message.handle())
                .add();

        channel.messageBuilder(S2CHighlightVillagerPacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(S2CHighlightVillagerPacket::encode)
                .decoder(S2CHighlightVillagerPacket::new)
                .consumerMainThread((message, context) -> message.handle())
                .add();
    }

    public static void sendToServer(Object message) {
        channel.sendToServer(message);
    }

    public static void sendToPlayer(ServerPlayer player, Object message) {
        channel.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void broadcast(Object message) {
        channel.send(PacketDistributor.ALL.noArg(), message);
    }

    public static ItemStack getEquippedBag(ServerPlayer player) {
        ThermoBagCapability capability = CapabilityEvents.get(player);
        if (capability == null) {
            return ItemStack.EMPTY;
        }
        ItemStack bag = capability.getEquippedBag().copy();
        // Clients only need the item for the back layer; never broadcast the contents.
        bag.setTag(null);
        return bag;
    }

    public static void broadcastEquippedBag(ServerPlayer player) {
        broadcast(new S2CSyncBagPacket(player.getUUID(), getEquippedBag(player)));
    }

    public static void broadcastEquippedBag(ServerPlayer player, ItemStack bag) {
        broadcast(new S2CSyncBagPacket(player.getUUID(), bag));
    }

    public static void sendEquippedBagTo(ServerPlayer receiver, ServerPlayer target) {
        sendToPlayer(receiver, new S2CSyncBagPacket(target.getUUID(), getEquippedBag(target)));
    }

    public static void sendAllEquippedBagsTo(ServerPlayer receiver) {
        if (receiver.getServer() == null) {
            return;
        }
        for (ServerPlayer target : receiver.getServer().getPlayerList().getPlayers()) {
            sendEquippedBagTo(receiver, target);
        }
    }
}
