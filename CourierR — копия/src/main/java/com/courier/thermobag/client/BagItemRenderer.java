package com.courier.thermobag.client;

import com.courier.thermobag.item.ThermoBagItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Renders the bag item with the same 3D backpack model that is drawn on the
 * player's back. Registered through {@link ThermoBagItem#initializeClient}.
 */
public class BagItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final ThermoBagModel model;

    public BagItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
        this.model = new ThermoBagModel(
                Minecraft.getInstance().getEntityModels().bakeLayer(ThermoBagModel.LAYER));
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (!(stack.getItem() instanceof ThermoBagItem)) {
            return;
        }

        poseStack.pushPose();
        // The backpack model uses player pixel space. Move its centre to
        // (0.5, 0.5, 0.5) so the vanilla item display transform rotates the bag
        // around its own centre instead of a corner.
        poseStack.translate(0.5F, 0.15625F, 0.218125F);
        VertexConsumer consumer = buffer.getBuffer(
                RenderType.entityCutoutNoCull(ThermoBagLayer.texture(stack)));
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
