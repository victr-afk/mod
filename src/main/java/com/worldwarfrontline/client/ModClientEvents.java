package com.worldwarfrontline.client;

import com.worldwarfrontline.WorldWarFrontline;
import com.worldwarfrontline.client.model.PlaneModel;
import com.worldwarfrontline.client.model.TankModel;
import com.worldwarfrontline.client.model.TruckModel;
import com.worldwarfrontline.client.model.SoldierVillagerModel;
import com.worldwarfrontline.registry.ModEntities;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = WorldWarFrontline.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientEvents {
    private static final ResourceLocation SOLDIER_BLUE_TEXTURE = new ResourceLocation("minecraft", "textures/entity/villager/villager.png");
    private static final ResourceLocation SOLDIER_RED_TEXTURE = new ResourceLocation("minecraft", "textures/entity/zombie_villager/zombie_villager.png");
    private static final ResourceLocation CIVILIAN_TEXTURE = new ResourceLocation("minecraft", "textures/entity/villager/villager.png");

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TankModel.LAYER, TankModel::createBodyLayer);
        event.registerLayerDefinition(PlaneModel.LAYER, PlaneModel::createBodyLayer);
        event.registerLayerDefinition(TruckModel.LAYER, TruckModel::createBodyLayer);
        event.registerLayerDefinition(SoldierVillagerModel.LAYER, SoldierVillagerModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.FRONTLINE_SOLDIER.get(), SoldierRenderer::new);
        event.registerEntityRenderer(ModEntities.CIVILIAN.get(), CivilianRenderer::new);
        event.registerEntityRenderer(ModEntities.TRANSPORT_TRUCK.get(), TruckRenderer::new);
        event.registerEntityRenderer(ModEntities.TANK.get(), TankRenderer::new);
        event.registerEntityRenderer(ModEntities.RECON_PLANE.get(), PlaneRenderer::new);
    }

    private static class TankRenderer extends MobRenderer<com.worldwarfrontline.entity.TankVehicle, TankModel> {
        private static final ResourceLocation TEXTURE = new ResourceLocation(WorldWarFrontline.MODID, "textures/entity/tank.png");
        TankRenderer(EntityRendererProvider.Context context) { super(context, new TankModel(context.bakeLayer(TankModel.LAYER)), 0.9F); }
        @Override public ResourceLocation getTextureLocation(com.worldwarfrontline.entity.TankVehicle entity) { return TEXTURE; }
    }
    private static class PlaneRenderer extends MobRenderer<com.worldwarfrontline.entity.ReconPlane, PlaneModel> {
        private static final ResourceLocation TEXTURE = new ResourceLocation(WorldWarFrontline.MODID, "textures/entity/plane.png");
        PlaneRenderer(EntityRendererProvider.Context context) { super(context, new PlaneModel(context.bakeLayer(PlaneModel.LAYER)), 0.8F); }
        @Override public ResourceLocation getTextureLocation(com.worldwarfrontline.entity.ReconPlane entity) { return TEXTURE; }
    }
    private static class TruckRenderer extends MobRenderer<com.worldwarfrontline.entity.TransportTruck, TruckModel> {
        private static final ResourceLocation TEXTURE = new ResourceLocation(WorldWarFrontline.MODID, "textures/entity/truck.png");
        TruckRenderer(EntityRendererProvider.Context context) { super(context, new TruckModel(context.bakeLayer(TruckModel.LAYER)), 0.8F); }
        @Override public ResourceLocation getTextureLocation(com.worldwarfrontline.entity.TransportTruck entity) { return TEXTURE; }
    }
    private static class CivilianRenderer extends HumanoidMobRenderer<com.worldwarfrontline.entity.Civilian, HumanoidModel<com.worldwarfrontline.entity.Civilian>> {
        CivilianRenderer(EntityRendererProvider.Context context) { super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)), 0.5F); }
        @Override public ResourceLocation getTextureLocation(com.worldwarfrontline.entity.Civilian entity) { return CIVILIAN_TEXTURE; }
    }
    private static class SoldierRenderer extends MobRenderer<com.worldwarfrontline.entity.FrontlineSoldier, SoldierVillagerModel> {
        SoldierRenderer(EntityRendererProvider.Context context) {
            super(context, new SoldierVillagerModel(context.bakeLayer(SoldierVillagerModel.LAYER)), 0.5F);
        }
        @Override public ResourceLocation getTextureLocation(com.worldwarfrontline.entity.FrontlineSoldier entity) {
            return entity.isBlueFaction() ? SOLDIER_BLUE_TEXTURE : SOLDIER_RED_TEXTURE;
        }
    }
}
