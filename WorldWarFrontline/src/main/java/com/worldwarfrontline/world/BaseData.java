package com.worldwarfrontline.world;

import com.worldwarfrontline.entity.FrontlineSoldier;
import com.worldwarfrontline.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import java.util.ArrayList;
import java.util.List;

/** Persistent strategic installations. Coordinates are stored per Overworld save. */
public class BaseData extends SavedData {
    public record Base(int x, int y, int z, boolean blue, String type) {}
    private final List<Base> bases = new ArrayList<>();
    private long ticks;

    public static BaseData load(CompoundTag tag) {
        BaseData data = new BaseData();
        ListTag list = tag.getList("Bases", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            String type = entry.getString("Type");
            if (isValidType(type)) data.bases.add(new Base(entry.getInt("X"), entry.getInt("Y"), entry.getInt("Z"), entry.getBoolean("Blue"), type));
        }
        data.ticks = tag.getLong("Ticks");
        return data;
    }

    @Override public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Base base : bases) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("X", base.x()); entry.putInt("Y", base.y()); entry.putInt("Z", base.z());
            entry.putBoolean("Blue", base.blue()); entry.putString("Type", base.type()); list.add(entry);
        }
        tag.put("Bases", list); tag.putLong("Ticks", ticks); return tag;
    }

    public static BaseData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(BaseData::load, BaseData::new, "worldwarfrontline_bases");
    }

    public static boolean isValidType(String type) {
        return type.equals("hq") || type.equals("barracks") || type.equals("hospital") || type.equals("warehouse");
    }

    public void add(Base base) {
        bases.removeIf(b -> b.x() == base.x() && b.z() == base.z() && b.blue() == base.blue() && b.type().equals(base.type()));
        bases.add(base); setDirty();
    }
    public List<Base> getBases() { return List.copyOf(bases); }

    /** Called on the server. Returns true once per 1,200 loaded Overworld ticks. */
    public boolean tickAndShouldProcess() {
        ticks++;
        if (ticks % 1200L == 0L) { setDirty(); return true; }
        return false;
    }

    public void process(ServerLevel level) {
        SupplyData supplies = SupplyData.get(level);
        for (Base base : bases) {
            if (base.type().equals("warehouse")) supplies.add(base.blue(), 8);
            else if (base.type().equals("hq")) supplies.add(base.blue(), 3);
            else if (base.type().equals("barracks")) {
                BlockPos pos = new BlockPos(base.x(), base.y(), base.z());
                AABB area = new AABB(pos).inflate(24, 12, 24);
                long count = level.getEntitiesOfClass(FrontlineSoldier.class, area,
                        soldier -> soldier.isAlive() && soldier.isBlueFaction() == base.blue()).size();
                if (count < 6) {
                    FrontlineSoldier soldier = ModEntities.FRONTLINE_SOLDIER.get().create(level);
                    if (soldier != null) {
                        soldier.setBlueFaction(base.blue());
                        soldier.moveTo(base.x() + 0.5, base.y(), base.z() + 0.5, level.random.nextFloat() * 360F, 0F);
                        level.addFreshEntity(soldier);
                    }
                }
            }
        }
        // Hospitals provide a small periodic recovery aura to nearby friendly infantry.
        for (Base base : bases) {
            if (!base.type().equals("hospital")) continue;
            AABB area = new AABB(new BlockPos(base.x(), base.y(), base.z())).inflate(12, 6, 12);
            for (FrontlineSoldier soldier : level.getEntitiesOfClass(FrontlineSoldier.class, area,
                    s -> s.isAlive() && s.isBlueFaction() == base.blue() && s.getHealth() < s.getMaxHealth())) {
                soldier.heal(2.0F);
            }
        }
    }
}
