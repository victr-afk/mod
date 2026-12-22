package com.worldwarfrontline.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.ArrayList;
import java.util.List;

/** Persistent rear-area depots registered by operators. */
public class DepotData extends SavedData {
    public record Depot(int x, int y, int z, boolean blue) {}
    private final List<Depot> depots = new ArrayList<>();
    private long ticks;

    public static DepotData load(CompoundTag tag) {
        DepotData data = new DepotData();
        ListTag list = tag.getList("Depots", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            data.depots.add(new Depot(entry.getInt("X"), entry.getInt("Y"), entry.getInt("Z"), entry.getBoolean("Blue")));
        }
        data.ticks = tag.getLong("Ticks");
        return data;
    }

    @Override public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Depot depot : depots) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("X", depot.x()); entry.putInt("Y", depot.y()); entry.putInt("Z", depot.z());
            entry.putBoolean("Blue", depot.blue()); list.add(entry);
        }
        tag.put("Depots", list); tag.putLong("Ticks", ticks); return tag;
    }

    public static DepotData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(DepotData::load, DepotData::new, "worldwarfrontline_depots");
    }
    public void add(Depot depot) { depots.removeIf(d -> d.x() == depot.x() && d.z() == depot.z() && d.blue() == depot.blue()); depots.add(depot); setDirty(); }
    public List<Depot> getDepots() { return List.copyOf(depots); }
    /** Every 6,000 loaded Overworld ticks, each registered depot contributes stock to its faction. */
    public boolean tickDelivery() { ticks++; if (ticks % 6000L == 0L) { setDirty(); return true; } return false; }
}
