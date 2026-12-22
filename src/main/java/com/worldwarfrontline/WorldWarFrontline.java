package com.worldwarfrontline;

import com.mojang.logging.LogUtils;
import com.worldwarfrontline.registry.ModEntities;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(WorldWarFrontline.MODID)
public class WorldWarFrontline {
    public static final String MODID = "worldwarfrontline";
    public static final Logger LOGGER = LogUtils.getLogger();

    public WorldWarFrontline() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITY_TYPES.register(modBus);
        com.worldwarfrontline.registry.ModItems.ITEMS.register(modBus);
        modBus.addListener(this::createAttributes);
        MinecraftForge.EVENT_BUS.register(new com.worldwarfrontline.world.FrontlineEvents());
        MinecraftForge.EVENT_BUS.register(new com.worldwarfrontline.command.MobilizationCommand());
        MinecraftForge.EVENT_BUS.register(new com.worldwarfrontline.command.BaseCommand());
        MinecraftForge.EVENT_BUS.register(new com.worldwarfrontline.command.VillageCommand());
        MinecraftForge.EVENT_BUS.register(new com.worldwarfrontline.command.CampCommand());
        MinecraftForge.EVENT_BUS.register(new com.worldwarfrontline.command.CapitalCommand());
        MinecraftForge.EVENT_BUS.register(new com.worldwarfrontline.command.CampaignCommand());
    }

    private void createAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.FRONTLINE_SOLDIER.get(), com.worldwarfrontline.entity.FrontlineSoldier.createAttributes().build());
        event.put(ModEntities.CIVILIAN.get(), com.worldwarfrontline.entity.Civilian.createAttributes().build());
        event.put(ModEntities.TRANSPORT_TRUCK.get(), com.worldwarfrontline.entity.TransportTruck.createAttributes().build());
        event.put(ModEntities.TANK.get(), com.worldwarfrontline.entity.TankVehicle.createAttributes().build());
        event.put(ModEntities.RECON_PLANE.get(), com.worldwarfrontline.entity.ReconPlane.createAttributes().build());
    }
}
