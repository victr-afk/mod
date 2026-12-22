package com.worldwarfrontline.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Persistent campaign capitals and one-time victory state. */
public class CapitalData extends SavedData {
    public record Capital(String name, int x, int y, int z, boolean configured) {}
    private Capital blue = new Capital("Blue Capital", -128, 64, 0, true);
    private Capital red = new Capital("Red Capital", 128, 64, 0, true);
    private String victor = "";

    public static CapitalData load(CompoundTag tag) {
        CapitalData d = new CapitalData();
        d.blue = read(tag, "Blue", d.blue);
        d.red = read(tag, "Red", d.red);
        d.victor = tag.getString("Victor");
        return d;
    }
    private static Capital read(CompoundTag t, String key, Capital fallback) {
        if (!t.contains(key)) return fallback;
        CompoundTag c = t.getCompound(key);
        return new Capital(c.getString("Name"), c.getInt("X"), c.getInt("Y"), c.getInt("Z"), c.getBoolean("Configured"));
    }
    private static void write(CompoundTag t, String key, Capital c) {
        CompoundTag v = new CompoundTag(); v.putString("Name", c.name()); v.putInt("X", c.x());
        v.putInt("Y", c.y()); v.putInt("Z", c.z()); v.putBoolean("Configured", c.configured()); t.put(key, v);
    }
    public static CapitalData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(CapitalData::load, CapitalData::new, "worldwarfrontline_capitals");
    }
    @Override public CompoundTag save(CompoundTag tag) { write(tag, "Blue", blue); write(tag, "Red", red); tag.putString("Victor", victor); return tag; }
    public Capital getBlue() { return blue; }
    public Capital getRed() { return red; }
    public String getVictor() { return victor; }
    public void set(boolean isBlue, String name, BlockPos pos) {
        Capital c = new Capital(name, pos.getX(), pos.getY(), pos.getZ(), true);
        if (isBlue) blue = c; else red = c;
        setDirty();
    }
    /** Blue advances toward positive X; Red advances toward negative X. */
    public String checkVictory(int frontX) {
        if (!victor.isEmpty()) return "";
        if (red.configured() && frontX >= red.x()) victor = "BLUE";
        else if (blue.configured() && frontX <= blue.x()) victor = "RED";
        if (!victor.isEmpty()) { setDirty(); return victor; }
        return "";
    }
}
