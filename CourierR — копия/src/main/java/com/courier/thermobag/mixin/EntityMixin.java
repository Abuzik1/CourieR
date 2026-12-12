package com.courier.thermobag.mixin;

import com.courier.thermobag.client.ClientHighlightData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.extensions.IForgeEntity;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Marks the highlighted villager as "has a custom outline". Vanilla uses this
 * flag to decide whether to run its {@code entity_outline} post-processing
 * pass; without it the raw silhouette written by
 * {@link com.courier.thermobag.client.VillagerHighlightRenderer} would be
 * blitted as a solid green model. The entity is still rendered normally and
 * the check is client-side only, so other players are unaffected.
 */
@Mixin(value = Entity.class, remap = false)
public abstract class EntityMixin implements IForgeEntity {
    @Override
    public boolean hasCustomOutlineRendering(Player player) {
        return ClientHighlightData.isHighlighted((Entity) (Object) this);
    }
}
