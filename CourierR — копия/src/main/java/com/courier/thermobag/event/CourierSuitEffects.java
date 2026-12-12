package com.courier.thermobag.event;

import com.courier.thermobag.ThermoBagMod;
import com.courier.thermobag.item.CourierSuitItem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Applies the courier suit's Speed I / Resistance I / Haste I effects while
 * the suit is worn.
 *
 * <p>The effects are deliberately short-lived and refreshed while the suit is
 * equipped, instead of being permanent. This makes removal immediate and also
 * lets milk work correctly: after drinking milk the suit's effects are
 * suppressed until the suit is taken off and put back on. Potion effects of
 * the same type are never overwritten, and only effects created by the suit
 * are removed when it is taken off.</p>
 */
@Mod.EventBusSubscriber(modid = ThermoBagMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CourierSuitEffects {
    private static final int DURATION = 200;
    private static final int REFRESH_THRESHOLD = 100;

    private static final MobEffect[] EFFECTS = {
            MobEffects.MOVEMENT_SPEED,
            MobEffects.DAMAGE_RESISTANCE,
            MobEffects.DIG_SPEED
    };

    private static final Map<UUID, SuitState> STATES = new HashMap<>();

    private CourierSuitEffects() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.isDeadOrDying() || player.isSpectator()) {
            return;
        }

        boolean wearing = isWearingSuit(player);
        SuitState state = STATES.computeIfAbsent(player.getUUID(), id -> new SuitState());

        if (wearing) {
            if (!state.wearing) {
                // Freshly equipped: an earlier milk suppression no longer applies.
                state.wearing = true;
                state.milkSuppressed = false;
                state.applied.clear();
            }
            if (!state.milkSuppressed) {
                applyEffects(player, state);
            }
        } else {
            if (state.wearing) {
                removeAppliedEffects(player, state);
                state.wearing = false;
            }
            state.milkSuppressed = false;
        }
    }

    /**
     * Milk removes every potion effect. Remember that the suit effects were
     * cleared so they are not immediately re-applied while the suit stays on.
     * Taking the suit off and putting it on again restores them.
     */
    @SubscribeEvent
    public static void onUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!event.getItem().is(Items.MILK_BUCKET)) {
            return;
        }
        if (!isWearingSuit(player)) {
            return;
        }

        SuitState state = STATES.computeIfAbsent(player.getUUID(), id -> new SuitState());
        for (MobEffect effect : EFFECTS) {
            player.removeEffect(effect);
        }
        state.applied.clear();
        state.milkSuppressed = true;
        state.wearing = true;
    }

    /**
     * Never carry effect timers through death. If the suit survives the death
     * (for example with keepInventory), the normal tick handler restores the
     * effects on the next tick.
     */
    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        for (MobEffect effect : EFFECTS) {
            player.removeEffect(effect);
        }
        STATES.remove(player.getUUID());
    }

    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            STATES.remove(player.getUUID());
        }
    }

    private static boolean isWearingSuit(ServerPlayer player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        return chest.getItem() instanceof CourierSuitItem;
    }

    private static void applyEffects(ServerPlayer player, SuitState state) {
        for (MobEffect effect : EFFECTS) {
            MobEffectInstance current = player.getEffect(effect);

            if (current == null) {
                player.addEffect(createEffect(effect));
                state.applied.add(effect);
                continue;
            }

            if (!state.applied.contains(effect)) {
                // A potion or another source owns this effect. Leave it alone.
                continue;
            }

            if (current.getAmplifier() != 0 || current.getDuration() > DURATION) {
                // A stronger/longer potion replaced the suit's effect; stop
                // treating it as ours so removing the suit cannot remove it.
                state.applied.remove(effect);
            } else if (current.getDuration() <= REFRESH_THRESHOLD) {
                player.addEffect(createEffect(effect));
            }
        }
    }

    private static MobEffectInstance createEffect(MobEffect effect) {
        // visible=false hides the potion particles, showIcon=false hides the
        // effect icon in the HUD corner. The effect itself is unchanged.
        return new MobEffectInstance(effect, DURATION, 0, false, false, false);
    }

    private static void removeAppliedEffects(ServerPlayer player, SuitState state) {
        for (MobEffect effect : EFFECTS) {
            if (!state.applied.contains(effect)) {
                continue;
            }
            MobEffectInstance current = player.getEffect(effect);
            if (current != null && current.getAmplifier() == 0 && current.getDuration() <= DURATION) {
                player.removeEffect(effect);
            }
        }
        state.applied.clear();
    }

    private static final class SuitState {
        private boolean wearing;
        private boolean milkSuppressed;
        private final Set<MobEffect> applied = new HashSet<>();
    }
}
