package com.worldwarfrontline.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;

/** Persistent multi-sector front simulation. Each lane can advance independently. */
public class SectorFrontData extends SavedData {
    public static final int SECTOR_COUNT = 5;
    private final int[] fronts = {-32, -16, 0, 16, 32};
    private final int[] owners = {0, 0, 0, 0, 0}; // -1 red, 0 contested, 1 blue
    private long updates;

    public static SectorFrontData load(CompoundTag tag) {
        SectorFrontData data = new SectorFrontData();
        data.updates = tag.getLong("Updates");
        ListTag lanes = tag.getList("Lanes", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(SECTOR_COUNT, lanes.size()); i++) {
            CompoundTag lane = lanes.getCompound(i);
            data.fronts[i] = lane.getInt("FrontX");
            data.owners[i] = Math.max(-1, Math.min(1, lane.getInt("Owner")));
        }
        return data;
    }

    public static SectorFrontData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(SectorFrontData::load, SectorFrontData::new, "worldwarfrontline_sectors");
    }

    @Override public CompoundTag save(CompoundTag tag) {
        tag.putLong("Updates", updates);
        ListTag lanes = new ListTag();
        for (int i = 0; i < SECTOR_COUNT; i++) {
            CompoundTag lane = new CompoundTag();
            lane.putInt("FrontX", fronts[i]);
            lane.putInt("Owner", owners[i]);
            lane.putInt("Lane", i);
            lanes.add(lane);
        }
        tag.put("Lanes", lanes);
        return tag;
    }

    public void advance(ServerLevel level, int globalFront, int direction) {
        updates++;
        for (int i = 0; i < SECTOR_COUNT; i++) {
            // Different lanes move at different rates, creating a less uniform front.
            int step = (i == 2 || updates % 3 == 0) ? 8 : 4;
            int target = globalFront + (i - 2) * 18;
            int old = fronts[i];
            if (fronts[i] < target) fronts[i] = Math.min(target, fronts[i] + step);
            else if (fronts[i] > target) fronts[i] = Math.max(target, fronts[i] - step);
            int previousOwner = owners[i];
            owners[i] = fronts[i] > 12 ? 1 : fronts[i] < -12 ? -1 : 0;
            if (owners[i] != previousOwner && owners[i] != 0) {
                level.getServer().getPlayerList().broadcastSystemMessage(
                    Component.literal((owners[i] == 1 ? "Blue" : "Red") + " forces control sector " + (i + 1) + "."), false);
            }
            // Mark sector boundaries with low-profile defensive lines around the current contact area.
            int z = (i - 2) * 32;
            if (Math.abs(fronts[i] - old) >= 4) {
                TrenchBuilder.buildLine(level, fronts[i] - 8, z, 12);
                TrenchBuilder.buildLine(level, fronts[i] + 8, z, 12);
            }
        }
        setDirty();
    }

    public int getFront(int lane) { return fronts[Math.max(0, Math.min(SECTOR_COUNT - 1, lane))]; }
    public int getOwner(int lane) { return owners[Math.max(0, Math.min(SECTOR_COUNT - 1, lane))]; }
    public List<String> describe() {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < SECTOR_COUNT; i++) {
            String owner = owners[i] == 1 ? "BLUE" : owners[i] == -1 ? "RED" : "CONTESTED";
            result.add("Sector " + (i + 1) + ": " + owner + " | front X=" + fronts[i] + " | Z=" + ((i - 2) * 32));
        }
        return result;
    }
}
