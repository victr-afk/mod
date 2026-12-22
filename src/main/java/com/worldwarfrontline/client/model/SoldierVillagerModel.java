package com.worldwarfrontline.client.model;

import com.worldwarfrontline.entity.FrontlineSoldier;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** A villager-shaped infantry model with the characteristic long nose. */
public class SoldierVillagerModel extends EntityModel<FrontlineSoldier> {
    public static final ModelLayerLocation LAYER =
        new ModelLayerLocation(new ResourceLocation("worldwarfrontline", "soldier_villager"), "main");
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart arms;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public SoldierVillagerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.arms = root.getChild("arms");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head",
            CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -10, -4, 8, 10, 8)
                .texOffs(24, 0).addBox(-1, -3, -7, 2, 4, 3),
            PartPose.offset(0, 0, 0));
        root.addOrReplaceChild("body",
            CubeListBuilder.create().texOffs(16, 20).addBox(-4, 0, -2, 8, 12, 4),
            PartPose.offset(0, 0, 0));
        root.addOrReplaceChild("arms",
            CubeListBuilder.create().texOffs(40, 20).addBox(-8, -2, -2, 16, 4, 4),
            PartPose.offset(0, 4, -1));
        root.addOrReplaceChild("right_leg",
            CubeListBuilder.create().texOffs(0, 20).addBox(-2, 0, -2, 4, 12, 4),
            PartPose.offset(-2, 12, 0));
        root.addOrReplaceChild("left_leg",
            CubeListBuilder.create().texOffs(0, 20).addBox(-2, 0, -2, 4, 12, 4),
            PartPose.offset(2, 12, 0));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(FrontlineSoldier entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        head.yRot = netHeadYaw * ((float)Math.PI / 180F);
        head.xRot = headPitch * ((float)Math.PI / 180F);
        rightLeg.xRot = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
        leftLeg.xRot = Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
        arms.xRot = -0.35F + Mth.cos(limbSwing * 0.6662F + (float)Math.PI) * 0.35F * limbSwingAmount;
        arms.yRot = 0.0F;
        arms.zRot = 0.0F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack poseStack,
            com.mojang.blaze3d.vertex.VertexConsumer buffer, int packedLight,
            int packedOverlay, float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
