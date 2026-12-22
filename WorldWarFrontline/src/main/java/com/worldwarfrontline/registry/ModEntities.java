package com.worldwarfrontline.registry;

import com.worldwarfrontline.WorldWarFrontline;
import com.worldwarfrontline.entity.Civilian;
import com.worldwarfrontline.entity.FrontlineSoldier;
import com.worldwarfrontline.entity.TransportTruck;
import com.worldwarfrontline.entity.TankVehicle;
import com.worldwarfrontline.entity.ReconPlane;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, WorldWarFrontline.MODID);
    public static final RegistryObject<EntityType<FrontlineSoldier>> FRONTLINE_SOLDIER = ENTITY_TYPES.register("frontline_soldier",
        () -> EntityType.Builder.of(FrontlineSoldier::new, MobCategory.MONSTER).sized(0.6F, 1.85F).clientTrackingRange(64).build("frontline_soldier"));
    public static final RegistryObject<EntityType<TransportTruck>> TRANSPORT_TRUCK = ENTITY_TYPES.register("transport_truck",
        () -> EntityType.Builder.of(TransportTruck::new, MobCategory.MISC).sized(1.8F, 1.7F).clientTrackingRange(64).build("transport_truck"));
    public static final RegistryObject<EntityType<TankVehicle>> TANK = ENTITY_TYPES.register("tank",
        () -> EntityType.Builder.of(TankVehicle::new, MobCategory.MISC).sized(2.8F, 1.8F).clientTrackingRange(80).build("tank"));
    public static final RegistryObject<EntityType<ReconPlane>> RECON_PLANE = ENTITY_TYPES.register("recon_plane",
        () -> EntityType.Builder.of(ReconPlane::new, MobCategory.MISC).sized(3.2F, 1.2F).clientTrackingRange(96).build("recon_plane"));
    public static final RegistryObject<EntityType<Civilian>> CIVILIAN = ENTITY_TYPES.register("civilian",
        () -> EntityType.Builder.of(Civilian::new, MobCategory.CREATURE).sized(0.6F, 1.8F).clientTrackingRange(48).build("civilian"));
}
