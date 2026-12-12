package com.courier.thermobag.client;

import com.courier.thermobag.ThermoBagMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * Full-body courier suit model: yellow sleeves, trousers, a vest and a hood
 * that leaves the face open. It is rendered from the chest armour slot, so the
 * visibility override also keeps the head and both legs visible.
 */
public class CourierSuitArmorModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            new ResourceLocation(ThermoBagMod.MODID, "courier_suit_armor"), "main");
    public static final ResourceLocation TEXTURE = new ResourceLocation(ThermoBagMod.MODID,
            "textures/models/armor/courier_suit_layer_1.png");

    public CourierSuitArmorModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();

        // Torso: yellow vest with a reflective stripe, two pockets and a collar.
        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.05F, 0.0F, -2.05F, 8.1F, 12.0F, 4.1F,
                                new CubeDeformation(0.02F))
                        .texOffs(28, 0).addBox(-4.15F, 2.0F, -2.25F, 8.3F, 1.0F, 0.25F)
                        .texOffs(28, 4).addBox(-4.15F, 7.0F, -2.25F, 3.5F, 1.0F, 0.25F)
                        .texOffs(37, 4).addBox(0.65F, 7.0F, -2.25F, 3.5F, 1.0F, 0.25F)
                        .texOffs(28, 8).addBox(-4.2F, -0.4F, -2.2F, 8.4F, 1.0F, 4.4F),
                PartPose.ZERO);

        // Sleeves cover the whole arm, with a grey cuff at the wrist.
        root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                        .texOffs(0, 20).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.03F))
                        .texOffs(0, 38).addBox(-3.05F, 8.0F, -2.05F, 4.1F, 1.0F, 4.1F),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                        .texOffs(20, 20).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.03F))
                        .texOffs(20, 38).addBox(-1.05F, 8.0F, -2.05F, 4.1F, 1.0F, 4.1F),
                PartPose.offset(5.0F, 2.0F, 0.0F));

        // Yellow trousers with a reflective band above the ankle. The slightly
        // larger deformation keeps the trousers in front of the player's own
        // legs in the inventory preview as well as in the world.
        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                        .texOffs(0, 45).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.08F))
                        .texOffs(0, 63).addBox(-2.1F, 9.0F, -2.1F, 4.2F, 1.0F, 4.2F),
                PartPose.offset(-1.9F, 12.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                        .texOffs(20, 45).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F,
                                new CubeDeformation(0.08F))
                        .texOffs(20, 63).addBox(-2.1F, 9.0F, -2.1F, 4.2F, 1.0F, 4.2F),
                PartPose.offset(1.9F, 12.0F, 0.0F));

        // Hood: top, back, two sides and a brim. The face stays open.
        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(56, 0).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 1.5F, 9.0F)
                        .texOffs(56, 14).addBox(-4.5F, -8.5F, 4.0F, 9.0F, 8.5F, 1.5F)
                        .texOffs(56, 26).addBox(-4.5F, -8.5F, -4.5F, 1.5F, 8.5F, 8.5F)
                        .texOffs(78, 26).addBox(3.0F, -8.5F, -4.5F, 1.5F, 8.5F, 8.5F)
                        .texOffs(56, 45).addBox(-4.5F, -7.8F, -5.2F, 9.0F, 1.0F, 1.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }

    /**
     * Vanilla hides every part that is not used by the chest slot, including
     * the head and legs. The courier suit covers the whole body, so those parts
     * stay visible even when the suit is rendered as chest armour.
     */
    @Override
    public void setAllVisible(boolean visible) {
        super.setAllVisible(visible);
        if (!visible) {
            this.head.visible = true;
            this.rightLeg.visible = true;
            this.leftLeg.visible = true;
        }
    }
}
