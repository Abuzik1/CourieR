package com.courier.thermobag.mixin;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.client.ForgeHooksClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The vanilla inventory screen lists every active effect, ignoring the
 * "show icon" flag of the effect instance. The courier suit marks its effects
 * with showIcon=false so they stay invisible in the HUD; this hook applies the
 * same rule to the inventory effect list, so only effects that are meant to be
 * visible are rendered there.
 */
@Mixin(value = ForgeHooksClient.class, remap = false)
public abstract class ForgeHooksClientMixin {
    @Inject(method = "shouldRenderEffect", at = @At("HEAD"), cancellable = true, remap = false)
    private static void thermobag$hideEffectsWithoutIcon(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        if (!effect.showIcon()) {
            cir.setReturnValue(false);
        }
    }
}
