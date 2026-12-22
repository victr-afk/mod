package com.worldwarfrontline.registry;

import com.worldwarfrontline.WorldWarFrontline;
import com.worldwarfrontline.item.RifleItem;
import com.worldwarfrontline.item.VehicleWeaponItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, WorldWarFrontline.MODID);

    public static final RegistryObject<Item> SERVICE_RIFLE = ITEMS.register("service_rifle",
        () -> new RifleItem(new Item.Properties().durability(420), 6.0D, 5.0F, 12));
    public static final RegistryObject<Item> SUBMACHINE_GUN = ITEMS.register("submachine_gun",
        () -> new RifleItem(new Item.Properties().durability(520), 3.5D, 4.2F, 4));
    public static final RegistryObject<Item> HEAVY_RIFLE = ITEMS.register("heavy_rifle",
        () -> new RifleItem(new Item.Properties().durability(300), 9.0D, 6.0F, 22));

    public static final RegistryObject<Item> TANK_SHELL = ITEMS.register("tank_shell",
        () -> new VehicleWeaponItem(new Item.Properties().stacksTo(16), VehicleWeaponItem.WeaponType.TANK_SHELL, 3.2F, 50));
    public static final RegistryObject<Item> AIRCRAFT_BOMB = ITEMS.register("aircraft_bomb",
        () -> new VehicleWeaponItem(new Item.Properties().stacksTo(8), VehicleWeaponItem.WeaponType.AIRCRAFT_BOMB, 4.8F, 100));

    private ModItems() {}
}
