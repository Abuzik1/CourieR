package com.courier.thermobag.client;

import com.courier.thermobag.ThermoBagMod;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Contributes a green silhouette of the order villager to the vanilla entity
 * outline buffer. Vanilla renders the outline buffer through its own
 * {@code entity_outline} post chain, which keeps the normal villager texture
 * and turns the silhouette into a thin glowing rim visible through blocks.
 *
 * <p>The silhouette is written into the shared {@link OutlineBufferSource}
 * used by vanilla and is flushed once per frame by {@code LevelRenderer};
 * flushing it here would skip the post-processing pass and paint a solid
 * green model instead. {@code EntityMixin} makes vanilla run that pass for
 * the highlighted villager. Everything is client-side, so other players never
 * see it and no potion effect, icon, particle or timer is involved.</p>
 */
@Mod.EventBusSubscriber(modid = ThermoBagMod.MODID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VillagerHighlightRenderer {
    /** The rim colour, matching a vanilla green glowing outline. */
    private static final int OUTLINE_RED = 0;
    private static final int OUTLINE_GREEN = 255;
    private static final int OUTLINE_BLUE = 0;

    /** Guards against the recursive render below firing this event again. */
    private static boolean renderingOutline;

    private VillagerHighlightRenderer() {
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post event) {
        if (renderingOutline) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!ClientHighlightData.isHighlighted(entity)) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !minecraft.levelRenderer.shouldShowEntityOutlines()) {
            return;
        }

        // Reuse vanilla's outline buffer so its post chain can process the
        // silhouette. Buffers are reused across frames; never allocate one
        // per frame (a fresh BufferBuilder grows to ~2 MB of native memory).
        OutlineBufferSource outline = minecraft.renderBuffers().outlineBufferSource();
        outline.setColor(OUTLINE_RED, OUTLINE_GREEN, OUTLINE_BLUE, 255);
        MultiBufferSource outlineOnly = type -> type.outline()
                .<VertexConsumer>map(outline::getBuffer)
                .orElse(NoopVertexConsumer.INSTANCE);

        LivingEntityRenderer renderer = event.getRenderer();
        float partialTick = event.getPartialTick();
        float yaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());

        renderingOutline = true;
        try {
            renderer.render(entity, yaw, partialTick, event.getPoseStack(), outlineOnly,
                    event.getPackedLight());
        } finally {
            renderingOutline = false;
            // Do NOT flush here: LevelRenderer.endOutlineBatch() runs at the
            // end of the frame and the following entityEffect pass converts
            // the silhouette into the actual thin outline.
        }
    }

    /** Swallows the layers that have no outline variant (name tags, eyes, ...). */
    private enum NoopVertexConsumer implements VertexConsumer {
        INSTANCE;

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
        }

        @Override
        public void unsetDefaultColor() {
        }
    }
}
