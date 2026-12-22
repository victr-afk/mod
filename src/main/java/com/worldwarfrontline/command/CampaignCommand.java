package com.worldwarfrontline.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.worldwarfrontline.entity.FrontlineSoldier;
import com.worldwarfrontline.registry.ModEntities;
import com.worldwarfrontline.world.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CampaignCommand {
    @SubscribeEvent public void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("wwf")
            .then(Commands.literal("status").executes(c -> {
                if (!(c.getSource().getLevel() instanceof ServerLevel level)) return 0;
                FrontlineData front = FrontlineData.get(level); SupplyData supplies = SupplyData.get(level);
                CommandData orders = CommandData.get(level); CapitalData capitals = CapitalData.get(level);
                c.getSource().sendSuccess(() -> Component.literal("=== WORLD WAR FRONTLINE === Front X=" + front.getFrontX()
                    + " | Blue supplies=" + supplies.getBlue() + " | Red supplies=" + supplies.getRed()
                    + " | Blue order=" + orders.getBlueOrder() + " | Red order=" + orders.getRedOrder()
                    + " | Campaign victor=" + (capitals.getVictor().isEmpty() ? "none" : capitals.getVictor())), false);
                for (String line : SectorFrontData.get(level).describe()) c.getSource().sendSuccess(() -> Component.literal(line), false);
                return 1;
            }))
            .then(Commands.literal("spawn").requires(s -> s.hasPermission(2))
                .then(Commands.literal("soldier")
                    .then(Commands.literal("blue").then(Commands.argument("count", IntegerArgumentType.integer(1, 32)).executes(c -> spawnSoldiers(c.getSource().getLevel() instanceof ServerLevel l ? l : null, c.getSource(), true, IntegerArgumentType.getInteger(c, "count"))))
                        .executes(c -> spawnSoldiers(c.getSource().getLevel() instanceof ServerLevel l ? l : null, c.getSource(), true, 4)))
                    .then(Commands.literal("red").then(Commands.argument("count", IntegerArgumentType.integer(1, 32)).executes(c -> spawnSoldiers(c.getSource().getLevel() instanceof ServerLevel l ? l : null, c.getSource(), false, IntegerArgumentType.getInteger(c, "count"))))
                        .executes(c -> spawnSoldiers(c.getSource().getLevel() instanceof ServerLevel l ? l : null, c.getSource(), false, 4))))));
    }
    private int spawnSoldiers(ServerLevel level, net.minecraft.commands.CommandSourceStack source, boolean blue, int count) {
        if (level == null) return 0;
        BlockPos base = BlockPos.containing(source.getPosition()); int made = 0;
        for (int i = 0; i < count; i++) {
            int x = base.getX() + level.random.nextInt(9) - 4, z = base.getZ() + level.random.nextInt(9) - 4;
            BlockPos p = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            FrontlineSoldier soldier = ModEntities.FRONTLINE_SOLDIER.get().create(level);
            if (soldier == null) continue;
            soldier.setBlueFaction(blue); soldier.moveTo(p.getX() + .5, p.getY(), p.getZ() + .5, level.random.nextFloat() * 360F, 0F);
            if (level.addFreshEntity(soldier)) made++;
        }
        final int total = made;
        source.sendSuccess(() -> Component.literal("Spawned " + total + " " + (blue ? "Blue" : "Red") + " frontline soldiers."), true);
        return total;
    }
}
