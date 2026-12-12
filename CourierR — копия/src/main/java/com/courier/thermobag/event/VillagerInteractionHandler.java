package com.courier.thermobag.event;

import com.courier.thermobag.ThermoBagMod;
import com.courier.thermobag.capability.CapabilityEvents;
import com.courier.thermobag.capability.ThermoBagCapability;
import com.courier.thermobag.menu.ThermoBagMenu;
import com.courier.thermobag.sound.BagSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ThermoBagMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VillagerInteractionHandler {
    private VillagerInteractionHandler() {
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }
        if (!(event.getTarget() instanceof Villager villager)) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ThermoBagCapability capability = CapabilityEvents.get(player);
        if (capability == null || capability.getEquippedBag().isEmpty()) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (player.distanceToSqr(villager) > 64.0D) {
            player.displayClientMessage(Component.translatable("message.thermobag.too_far"), true);
            return;
        }
        if (!villager.isAlive()) {
            return;
        }

        ItemStack bag = capability.getEquippedBag();

        // Right-clicking only opens the order screen. Taking, submitting and
        // cancelling orders all require an explicit button press in that screen.
        BagSounds.playOpen(player);
        ThermoBagMenu.open(player, bag, villager.getUUID(), villager.getName().getString(),
                ThermoBagMenu.Source.EQUIPPED, InteractionHand.MAIN_HAND);
    }
}
