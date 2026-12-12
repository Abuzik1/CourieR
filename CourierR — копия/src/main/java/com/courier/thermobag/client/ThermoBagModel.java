package com.courier.thermobag.client;

import com.courier.thermobag.ThermoBagMod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * A real 3D backpack: 12x12x5 px body plus flap, straps and handle.
 * The model is authored in the same pixel space as the player model, so the
 * body layer transform places it flush against the back (z = +2 px).
 */
public class ThermoBagModel extends EntityModel<Entity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            new ResourceLocation(ThermoBagMod.MODID, "thermo_bag"), "main");

    private final ModelPart bag;

    public ThermoBagModel(ModelPart root) {
        this.bag = root.getChild("bag");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("bag", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-6.0F, 0.0F, 0.0F, 12.0F, 12.0F, 5.0F)
                        .texOffs(0, 18).addBox(-6.0F, 1.0F, 5.01F, 12.0F, 4.0F, 1.0F)
                        .texOffs(0, 26).addBox(-5.0F, 1.0F, 5.02F, 2.0F, 10.0F, 1.0F)
                        .texOffs(8, 26).addBox(3.0F, 1.0F, 5.02F, 2.0F, 10.0F, 1.0F)
                        .texOffs(0, 40).addBox(-2.0F, -1.0F, 3.0F, 4.0F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 2.01F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // Static model: it follows the body part.
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
                               com.mojang.blaze3d.vertex.VertexConsumer buffer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.bag.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
