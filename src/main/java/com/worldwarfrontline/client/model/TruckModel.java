package com.worldwarfrontline.client.model;

import com.worldwarfrontline.entity.TransportTruck;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class TruckModel extends EntityModel<TransportTruck> {
    public static final ModelLayerLocation LAYER=new ModelLayerLocation(new ResourceLocation("worldwarfrontline","transport_truck"),"main");
    private final ModelPart root;
    public TruckModel(ModelPart root){this.root=root;}
    public static LayerDefinition createBodyLayer(){
        MeshDefinition mesh=new MeshDefinition(); PartDefinition root=mesh.getRoot();
        root.addOrReplaceChild("chassis",CubeListBuilder.create().texOffs(0,0).addBox(-8,-3,-17,16,5,34),PartPose.offset(0,14,0));
        root.addOrReplaceChild("hood",CubeListBuilder.create().texOffs(0,40).addBox(-7,-7,-17,14,7,10),PartPose.offset(0,14,0));
        root.addOrReplaceChild("cab",CubeListBuilder.create().texOffs(52,0).addBox(-7,-13,-8,14,10,10),PartPose.offset(0,14,0));
        root.addOrReplaceChild("cargo",CubeListBuilder.create().texOffs(52,22).addBox(-7,-10,3,14,10,13),PartPose.offset(0,14,0));
        for(int z : new int[]{-12,11}) for(int x : new int[]{-8,8}) root.addOrReplaceChild("wheel_"+x+"_"+z,CubeListBuilder.create().texOffs(0,54).addBox(-2,-5,-2,4,10,4),PartPose.offset(x,17,z));
        return LayerDefinition.create(mesh,128,80);
    }
    @Override public void setupAnim(TransportTruck entity,float limbSwing,float limbSwingAmount,float ageInTicks,float netHeadYaw,float headPitch){}
    @Override public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack pose,com.mojang.blaze3d.vertex.VertexConsumer buffer,int light,int overlay,float r,float g,float b,float a){root.render(pose,buffer,light,overlay,r,g,b,a);}
}
