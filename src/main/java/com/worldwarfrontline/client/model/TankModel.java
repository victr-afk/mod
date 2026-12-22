package com.worldwarfrontline.client.model;

import com.worldwarfrontline.entity.TankVehicle;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class TankModel extends EntityModel<TankVehicle> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("worldwarfrontline", "tank"), "main");
    private final ModelPart root;
    private final ModelPart turret;
    public TankModel(ModelPart root) { this.root = root; this.turret = root.getChild("turret"); }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(0,0).addBox(-12,-5,-18,24,8,36), PartPose.offset(0,15,0));
        root.addOrReplaceChild("upper", CubeListBuilder.create().texOffs(0,46).addBox(-10,-4,-14,20,7,28), PartPose.offset(0,10,0));
        root.addOrReplaceChild("left_track", CubeListBuilder.create().texOffs(0,24).addBox(-14,-4,-18,3,9,36), PartPose.offset(0,15,0));
        root.addOrReplaceChild("right_track", CubeListBuilder.create().texOffs(0,24).addBox(11,-4,-18,3,9,36), PartPose.offset(0,15,0));
        PartDefinition turret = root.addOrReplaceChild("turret", CubeListBuilder.create().texOffs(0,0).addBox(-7,-3,-7,14,6,14), PartPose.offset(0,8,-1));
        turret.addOrReplaceChild("barrel", CubeListBuilder.create().texOffs(40,0).addBox(-1.5F,-1.5F,-19,3,3,20), PartPose.offset(0,0,-5));
        return LayerDefinition.create(mesh, 128, 64);
    }
    @Override public void setupAnim(TankVehicle entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) { turret.yRot = netHeadYaw * ((float)Math.PI / 180F) * 0.25F; }
    @Override public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay, float r, float g, float b, float a) { root.render(pose, buffer, light, overlay, r, g, b, a); }
}
