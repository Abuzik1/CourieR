package com.courier.thermobag.client;

import com.courier.thermobag.item.ThermoBagItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ArmorStandArmorModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;

/**
 * Draws the thermal bag on an armour stand. The bag occupies the armour stand's
 * chest equipment slot, so vanilla already accepts it (the item is Equipable);
 * this layer makes it visible in the same 3D form as on a player's back.
 */
public class ArmorStandBagLayer extends RenderLayer<ArmorStand, ArmorStandArmorModel> {
    private final ThermoBagModel model;

    public ArmorStandBagLayer(RenderLayerParent<ArmorStand, ArmorStandArmorModel> parent,
                              EntityRendererProvider.Context context) {
        super(parent);
        this.model = new ThermoBagModel(context.bakeLayer(ThermoBagModel.LAYER));
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       ArmorStand stand, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack bag = stand.getItemBySlot(EquipmentSlot.CHEST);
        if (!(bag.getItem() instanceof ThermoBagItem)) {
            return;
        }

        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        VertexConsumer consumer = buffer.getBuffer(
                RenderType.entityCutoutNoCull(ThermoBagLayer.texture(bag)));
        this.model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
