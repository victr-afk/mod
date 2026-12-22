package com.worldwarfrontline.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;

/** Persistent registry for civilian relief camps. */
public class CampData extends SavedData {
    public record Camp(String name, int x, int y, int z, int capacity) {}
    private final List<Camp> camps = new ArrayList<>();

    public static CampData load(CompoundTag tag) {
        CampData data = new CampData();
        ListTag list = tag.getList("Camps", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            data.camps.add(new Camp(t.getString("Name"), t.getInt("X"), t.getInt("Y"), t.getInt("Z"),
                    Math.max(1, t.getInt("Capacity"))));
        }
        return data;
    }

    public static CampData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(CampData::load, CampData::new, "worldwarfrontline_camps");
    }

    @Override public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Camp camp : camps) {
            CompoundTag t = new CompoundTag();
            t.putString("Name", camp.name()); t.putInt("X", camp.x()); t.putInt("Y", camp.y());
            t.putInt("Z", camp.z()); t.putInt("Capacity", camp.capacity());
            list.add(t);
        }
        tag.put("Camps", list);
        return tag;
    }

    public void add(Camp camp) {
        camps.removeIf(existing -> existing.name().equalsIgnoreCase(camp.name()));
        camps.add(camp);
        setDirty();
    }

    public Camp find(String name) {
        return camps.stream().filter(c -> c.name().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public List<Camp> getCamps() { return List.copyOf(camps); }
}
