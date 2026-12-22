package com.worldwarfrontline.client.model;

import com.worldwarfrontline.entity.ReconPlane;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class PlaneModel extends EntityModel<ReconPlane> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation("worldwarfrontline", "recon_plane"), "main");
    private final ModelPart root; private final ModelPart propeller;
    public PlaneModel(ModelPart root) { this.root=root; this.propeller=root.getChild("propeller"); }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh=new MeshDefinition(); PartDefinition root=mesh.getRoot();
        root.addOrReplaceChild("fuselage",CubeListBuilder.create().texOffs(0,0).addBox(-3,-3,-18,6,6,36),PartPose.offset(0,0,0));
        root.addOrReplaceChild("wings",CubeListBuilder.create().texOffs(0,42).addBox(-22,-1,-5,44,2,12),PartPose.offset(0,0,0));
        root.addOrReplaceChild("tail",CubeListBuilder.create().texOffs(0,58).addBox(-10,-1,12,20,2,7),PartPose.offset(0,0,0));
        root.addOrReplaceChild("fin",CubeListBuilder.create().texOffs(48,42).addBox(-1,-7,12,2,8,7),PartPose.offset(0,0,0));
        root.addOrReplaceChild("cockpit",CubeListBuilder.create().texOffs(48,0).addBox(-2,-5,-6,4,3,7),PartPose.offset(0,0,0));
        root.addOrReplaceChild("propeller",CubeListBuilder.create().texOffs(48,18).addBox(-1,-13,-21,2,26,2).addBox(-7,-1,-21,14,2,2),PartPose.offset(0,0,0));
        return LayerDefinition.create(mesh,128,80);
    }
    @Override public void setupAnim(ReconPlane entity,float limbSwing,float limbSwingAmount,float ageInTicks,float netHeadYaw,float headPitch){propeller.zRot=ageInTicks*1.8F;}
    @Override public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack pose,com.mojang.blaze3d.vertex.VertexConsumer buffer,int light,int overlay,float r,float g,float b,float a){root.render(pose,buffer,light,overlay,r,g,b,a);}
}
