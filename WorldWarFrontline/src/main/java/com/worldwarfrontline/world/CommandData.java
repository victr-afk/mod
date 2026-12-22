package com.worldwarfrontline.world;

import com.worldwarfrontline.entity.FrontlineSoldier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;

/** Persistent strategic orders selected by the Blue and Red high commands. */
public class CommandData extends SavedData {
    private String blueOrder = CommanderAI.Order.DEFEND.name();
    private String redOrder = CommanderAI.Order.DEFEND.name();
    private long decisionTicks;

    public static CommandData load(CompoundTag tag) {
        CommandData data = new CommandData();
        if (tag.contains("BlueOrder")) data.blueOrder = valid(tag.getString("BlueOrder"));
        if (tag.contains("RedOrder")) data.redOrder = valid(tag.getString("RedOrder"));
        data.decisionTicks = tag.getLong("DecisionTicks");
        return data;
    }

    private static String valid(String value) {
        try { return CommanderAI.Order.valueOf(value).name(); }
        catch (IllegalArgumentException ex) { return CommanderAI.Order.DEFEND.name(); }
    }

    @Override public CompoundTag save(CompoundTag tag) {
        tag.putString("BlueOrder", blueOrder);
        tag.putString("RedOrder", redOrder);
        tag.putLong("DecisionTicks", decisionTicks);
        return tag;
    }

    public static CommandData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(CommandData::load, CommandData::new, "worldwarfrontline_commands");
    }

    public boolean tickAndShouldDecide() {
        decisionTicks++;
        if (decisionTicks % 1200L == 0L) { setDirty(); return true; }
        return false;
    }

    public void decide(ServerLevel level, int frontX) {
        SupplyData supplies = SupplyData.get(level);
        AABB blueArea = new AABB(frontX - 56, level.getMinBuildHeight(), -48, frontX + 8, level.getMaxBuildHeight(), 48);
        AABB redArea = new AABB(frontX - 8, level.getMinBuildHeight(), -48, frontX + 56, level.getMaxBuildHeight(), 48);
        int blueStrength = level.getEntitiesOfClass(FrontlineSoldier.class, blueArea, s -> s.isAlive() && s.isBlueFaction()).size();
        int redStrength = level.getEntitiesOfClass(FrontlineSoldier.class, redArea, s -> s.isAlive() && !s.isBlueFaction()).size();
        blueOrder = CommanderAI.chooseOrder(supplies.getBlue(), blueStrength, redStrength).name();
        redOrder = CommanderAI.chooseOrder(supplies.getRed(), redStrength, blueStrength).name();
        setDirty();
    }

    public CommanderAI.Order getBlueOrder() { return CommanderAI.Order.valueOf(valid(blueOrder)); }
    public CommanderAI.Order getRedOrder() { return CommanderAI.Order.valueOf(valid(redOrder)); }
}
