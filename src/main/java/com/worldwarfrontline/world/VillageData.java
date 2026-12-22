package com.worldwarfrontline.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import com.worldwarfrontline.registry.ModEntities;
import com.worldwarfrontline.entity.Civilian;
import com.worldwarfrontline.entity.TransportTruck;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;

/** Persistent strategic settlement registry. Villages are registered by an operator. */
public class VillageData extends SavedData {
    public record Village(String name, int x, int y, int z, int population, int owner, boolean evacuating) {}
    private final List<Village> villages = new ArrayList<>();
    private int tickCounter;

    public static VillageData load(CompoundTag tag) {
        VillageData data = new VillageData();
        data.tickCounter = tag.getInt("TickCounter");
        ListTag list = tag.getList("Villages", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag v = list.getCompound(i);
            data.villages.add(new Village(v.getString("Name"), v.getInt("X"), v.getInt("Y"), v.getInt("Z"),
                    Math.max(0, v.getInt("Population")), Math.max(-1, Math.min(1, v.getInt("Owner"))), v.getBoolean("Evacuating")));
        }
        return data;
    }

    public static VillageData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(VillageData::load, VillageData::new, "worldwarfrontline_villages");
    }

    @Override public CompoundTag save(CompoundTag tag) {
        tag.putInt("TickCounter", tickCounter);
        ListTag list = new ListTag();
        for (Village v : villages) {
            CompoundTag t = new CompoundTag();
            t.putString("Name", v.name()); t.putInt("X", v.x()); t.putInt("Y", v.y()); t.putInt("Z", v.z());
            t.putInt("Population", v.population()); t.putInt("Owner", v.owner()); t.putBoolean("Evacuating", v.evacuating());
            list.add(t);
        }
        tag.put("Villages", list);
        return tag;
    }

    public void register(String name, BlockPos pos, int population) {
        villages.removeIf(v -> v.name().equalsIgnoreCase(name));
        villages.add(new Village(name, pos.getX(), pos.getY(), pos.getZ(), population, 0, false));
        setDirty();
    }

    public List<Village> getVillages() { return List.copyOf(villages); }

    /** Updates strategic ownership and evacuation state; this tracks settlements without altering generated structures. */
    public void tick(ServerLevel level, int frontX) {
        if (++tickCounter < 100) return;
        tickCounter = 0;
        boolean changed = false;
        for (int i = 0; i < villages.size(); i++) {
            Village v = villages.get(i);
            int distance = Math.abs(v.x() - frontX);
            boolean evacuating = distance <= 48 && v.population() > 0;
            int owner = v.x() < frontX - 24 ? 1 : v.x() > frontX + 24 ? -1 : 0;
            if (owner != v.owner() || evacuating != v.evacuating()) {
                villages.set(i, new Village(v.name(), v.x(), v.y(), v.z(), v.population(), owner, evacuating));
                changed = true;
                if (evacuating && !v.evacuating()) {
                    level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("[WWF] " + v.name() + " is threatened. Civilian evacuation convoy dispatched."), false);
                    spawnEvacuation(level, v, frontX);
                }
                if (owner != v.owner() && owner != 0) {
                    level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("[WWF] " + v.name() + " is now controlled by " + (owner == 1 ? "Blue" : "Red") + " forces."), false);
                }
            }
        }
        if (changed) setDirty();
    }

    /** Spawns a convoy and seats civilians as real passengers before it departs. */
    private void spawnEvacuation(ServerLevel level, Village village, int frontX) {
        int safeDirection = village.x() <= frontX ? -1 : 1;
        int safeX = village.x() + safeDirection * 96;
        int safeZ = village.z() + 24;
        BlockPos busPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                new BlockPos(village.x(), 0, village.z()));
        BlockPos safePos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                new BlockPos(safeX, 0, safeZ));

        TransportTruck bus = ModEntities.TRANSPORT_TRUCK.get().create(level);
        if (bus != null) {
            bus.moveTo(busPos.getX() + 0.5, busPos.getY(), busPos.getZ() + 0.5,
                    safeDirection < 0 ? 180F : 0F, 0F);
            bus.dispatchEvacuation(safePos.getX(), safePos.getY(), safePos.getZ());
            level.addFreshEntity(bus);
        }

        int count = Math.min(6, Math.max(1, village.population()));
        for (int i = 0; i < count; i++) {
            int x = village.x() + level.random.nextInt(13) - 6;
            int z = village.z() + level.random.nextInt(13) - 6;
            BlockPos spawn = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos(x, 0, z));
            Civilian civilian = ModEntities.CIVILIAN.get().create(level);
            if (civilian == null) continue;
            civilian.moveTo(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5,
                    level.random.nextFloat() * 360F, 0F);
            level.addFreshEntity(civilian);
            if (bus != null && civilian.startRiding(bus, true)) {
                civilian.finishEvacuation();
            } else {
                civilian.beginEvacuation(new net.minecraft.world.phys.Vec3(
                        safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5));
            }
        }
        if (bus == null) {
            level.getServer().getPlayerList().broadcastSystemMessage(
                    Component.literal("[WWF] Evacuation bus unavailable. Civilians are leaving on foot."), false);
        }
    }

}
