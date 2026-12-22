package com.worldwarfrontline.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class FrontlineData extends SavedData {
    private int frontX;
    private int direction = 1;
    private long ticks;
    private boolean initialForcesDeployed;

    public static FrontlineData load(CompoundTag tag) {
        FrontlineData data = new FrontlineData();
        data.frontX = tag.getInt("FrontX");
        data.direction = tag.contains("Direction") ? tag.getInt("Direction") : 1;
        data.ticks = tag.getLong("Ticks");
        data.initialForcesDeployed = tag.getBoolean("InitialForcesDeployed");
        if (data.direction == 0) data.direction = 1;
        return data;
    }

    @Override public CompoundTag save(CompoundTag tag) {
        tag.putInt("FrontX", frontX);
        tag.putInt("Direction", direction);
        tag.putLong("Ticks", ticks);
        tag.putBoolean("InitialForcesDeployed", initialForcesDeployed);
        return tag;
    }

    public static FrontlineData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FrontlineData::load, FrontlineData::new, "worldwarfrontline_front");
    }

    public int getFrontX() { return frontX; }
    public boolean markInitialForcesDeployed() { if (initialForcesDeployed) return false; initialForcesDeployed = true; setDirty(); return true; }
    public void advance() {
        frontX += direction * 8;
        if (frontX >= 128) { frontX = 128; direction = -1; }
        if (frontX <= -128) { frontX = -128; direction = 1; }
        setDirty();
    }
    public boolean tickAndShouldAdvance() {
        ticks++;
        if (ticks % 1200L == 0L) { setDirty(); return true; }
        return false;
    }
}
