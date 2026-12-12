package com.courier.thermobag.network.packet;

import com.courier.thermobag.capability.CapabilityEvents;
import com.courier.thermobag.capability.ThermoBagCapability;
import com.courier.thermobag.item.ThermoBagItem;
import com.courier.thermobag.sound.BagSounds;
import com.courier.thermobag.menu.ThermoBagMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class C2SOpenBagPacket {
    private static final int MODE_MAIN_HAND = 0;
    private static final int MODE_OFF_HAND = 1;
    private static final int MODE_EQUIPPED = 2;

    private final int mode;

    public C2SOpenBagPacket(InteractionHand hand) {
        this.mode = hand == InteractionHand.OFF_HAND ? MODE_OFF_HAND : MODE_MAIN_HAND;
    }

    private C2SOpenBagPacket(int mode) {
        this.mode = mode;
    }

    /**
     * Opens the bag currently worn on the back, without needing it in a hand.
     */
    public static C2SOpenBagPacket equipped() {
        return new C2SOpenBagPacket(MODE_EQUIPPED);
    }

    public C2SOpenBagPacket(FriendlyByteBuf buffer) {
        this.mode = buffer.readByte() & 255;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeByte(this.mode);
    }

    public void handle(@Nullable ServerPlayer player) {
        if (player == null || player.isSpectator() || !player.isAlive()) {
            return;
        }
        if (player.containerMenu != player.inventoryMenu) {
            return;
        }

        if (this.mode == MODE_EQUIPPED) {
            ThermoBagCapability capability = CapabilityEvents.get(player);
            if (capability == null || capability.getEquippedBag().isEmpty()) {
                return;
            }
            ItemStack equipped = capability.getEquippedBag();
            if (!(equipped.getItem() instanceof ThermoBagItem)) {
                return;
            }
            ThermoBagMenu.open(player, equipped, null, null,
                    ThermoBagMenu.Source.EQUIPPED, InteractionHand.MAIN_HAND);
            BagSounds.playOpen(player);
            return;
        }

        InteractionHand hand = this.mode == MODE_OFF_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof ThermoBagItem)) {
            return;
        }

        // The held bag is opened in place. It is deliberately NOT equipped here,
        // which is what used to produce a second bag after opening and taking it off.
        ThermoBagMenu.open(player, stack, null, null, ThermoBagMenu.Source.HELD, hand);
        BagSounds.playOpen(player);
    }
}
