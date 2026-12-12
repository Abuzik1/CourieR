package com.courier.thermobag.capability;

import com.courier.thermobag.ThermoBagMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ThermoBagMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CapabilityEvents {
    /**
     * Extremely small safety net for the rare case where the respawned player's
     * capability is not attached yet when PlayerEvent.Clone fires.
     */
    private static final Map<UUID, CompoundTag> PENDING_RESTORE = new HashMap<>();

    private CapabilityEvents() {
    }

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player player) {
            if (!player.getCapability(ThermoBagProvider.CAPABILITY).isPresent()) {
                event.addCapability(new ResourceLocation(ThermoBagMod.MODID, "thermo_bag"), new ThermoBagProvider());
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        ThermoBagCapability oldCapability = event.getOriginal()
                .getCapability(ThermoBagProvider.CAPABILITY).resolve().orElse(null);
        CompoundTag saved = oldCapability == null ? null : oldCapability.serializeNBT();
        event.getOriginal().invalidateCaps();

        if (saved == null || saved.isEmpty()) {
            return;
        }

        ThermoBagCapability newCapability = event.getEntity()
                .getCapability(ThermoBagProvider.CAPABILITY).resolve().orElse(null);
        if (newCapability != null) {
            newCapability.deserializeNBT(saved);
        } else {
            PENDING_RESTORE.put(event.getEntity().getUUID(), saved);
        }
    }

    /**
     * Applies a clone restore that could not be applied immediately.
     */
    public static void restorePending(Player player) {
        CompoundTag saved = PENDING_RESTORE.remove(player.getUUID());
        if (saved == null) {
            return;
        }
        ThermoBagCapability capability = get(player);
        if (capability != null) {
            capability.deserializeNBT(saved);
        }
    }

    @Nullable
    public static ThermoBagCapability get(Player player) {
        return player.getCapability(ThermoBagProvider.CAPABILITY).resolve().orElse(null);
    }
}
