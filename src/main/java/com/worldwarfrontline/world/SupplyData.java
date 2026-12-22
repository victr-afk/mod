package com.worldwarfrontline.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Persistent abstract logistics stock for the two armies. */
public class SupplyData extends SavedData {
    private int blue = 100;
    private int red = 100;
    private long ticks;

    public static SupplyData load(CompoundTag tag) {
        SupplyData data = new SupplyData();
        data.blue = tag.contains("Blue") ? tag.getInt("Blue") : 100;
        data.red = tag.contains("Red") ? tag.getInt("Red") : 100;
        data.ticks = tag.getLong("Ticks");
        return data;
    }

    @Override public CompoundTag save(CompoundTag tag) {
        tag.putInt("Blue", blue);
        tag.putInt("Red", red);
        tag.putLong("Ticks", ticks);
        return tag;
    }

    public static SupplyData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(SupplyData::load, SupplyData::new, "worldwarfrontline_supplies");
    }

    public int getBlue() { return blue; }
    public int getRed() { return red; }

    public boolean consumeForBoth(int amount) {
        if (blue < amount || red < amount) return false;
        blue -= amount;
        red -= amount;
        setDirty();
        return true;
    }

    public void add(boolean blueFaction, int amount) {
        if (blueFaction) blue = Math.min(10000, blue + amount);
        else red = Math.min(10000, red + amount);
        setDirty();
    }

    /** Rear-area depots slowly replenish both armies over time. */
    public void tickReplenishment() {
        ticks++;
        if (ticks % 1200L == 0L) {
            blue = Math.min(10000, blue + 2);
            red = Math.min(10000, red + 2);
            setDirty();
        }
    }
}
