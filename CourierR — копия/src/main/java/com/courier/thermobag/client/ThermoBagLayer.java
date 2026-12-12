package com.courier.thermobag.client;

import com.courier.thermobag.ThermoBagMod;
import com.courier.thermobag.item.ThermoBagItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class ThermoBagLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private final ThermoBagModel model;

    public ThermoBagLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                          EntityRendererProvider.Context context) {
        super(parent);
        this.model = new ThermoBagModel(context.bakeLayer(ThermoBagModel.LAYER));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack bag = ClientBagData.get(player.getUUID());
        if (bag.isEmpty()) {
            return;
        }

        // The model is already positioned at the back plane (z = +2 px) in model space,
        // so the body transform is enough; the bag cannot float behind the player.
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture(bag)));
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }

    public static ResourceLocation texture(ItemStack bag) {
        String color = ThermoBagItem.colorFromIndex(ThermoBagItem.colorIndex(bag)).getName();
        return new ResourceLocation(ThermoBagMod.MODID, "textures/entity/" + color + "_thermo_bag.png");
    }
}
