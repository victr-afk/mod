package com.worldwarfrontline.command;

import com.worldwarfrontline.entity.TransportTruck;
import com.worldwarfrontline.registry.ModEntities;
import com.worldwarfrontline.world.DepotData;
import com.worldwarfrontline.world.FrontlineData;
import com.worldwarfrontline.world.SupplyData;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class MobilizationCommand {
    @SubscribeEvent public void register(RegisterCommandsEvent event) {
        var d = event.getDispatcher();
        d.register(Commands.literal("wwf").then(Commands.literal("mobilize").executes(c -> {
            if (!(c.getSource().getLevel() instanceof ServerLevel level) || c.getSource().getEntity() == null) return 0;
            BlockPos p = BlockPos.containing(c.getSource().getPosition());
            BlockPos spawn = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.offset(3, 0, 0));
            TransportTruck truck = ModEntities.TRANSPORT_TRUCK.get().create(level);
            if (truck == null) return 0;
            truck.moveTo(spawn.getX() + .5, spawn.getY(), spawn.getZ() + .5, c.getSource().getRotation().y, 0);
            truck.dispatchToFront(FrontlineData.get(level).getFrontX()); level.addFreshEntity(truck);
            c.getSource().sendSuccess(() -> Component.literal("Mobilization truck dispatched. Right-click it to board."), false); return 1;
        })));
        d.register(Commands.literal("wwf").then(Commands.literal("supply").executes(c -> {
            if (!(c.getSource().getLevel() instanceof ServerLevel level)) return 0;
            SupplyData s = SupplyData.get(level);
            c.getSource().sendSuccess(() -> Component.literal("Army supplies | Blue: " + s.getBlue() + " | Red: " + s.getRed()), false); return 1;
        }).then(Commands.literal("add").requires(s -> s.hasPermission(2))
            .then(Commands.literal("blue").then(Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 1000)).executes(c -> addSupply(c.getSource().getLevel() instanceof ServerLevel l ? l : null, c.getSource(), true, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "amount")))))
            .then(Commands.literal("red").then(Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 1000)).executes(c -> addSupply(c.getSource().getLevel() instanceof ServerLevel l ? l : null, c.getSource(), false, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "amount"))))))));
        d.register(Commands.literal("wwf").then(Commands.literal("depot").requires(s -> s.hasPermission(2))
            .then(Commands.literal("set").then(Commands.literal("blue").executes(c -> setDepot(c.getSource().getLevel() instanceof ServerLevel l ? l : null, c.getSource(), true)))
                .then(Commands.literal("red").executes(c -> setDepot(c.getSource().getLevel() instanceof ServerLevel l ? l : null, c.getSource(), false))))
            .then(Commands.literal("list").executes(c -> {
                if (!(c.getSource().getLevel() instanceof ServerLevel level)) return 0;
                var depots = DepotData.get(level).getDepots();
                c.getSource().sendSuccess(() -> Component.literal("Registered depots: " + depots.size() + " | " + depots), false); return depots.size();
            }))));
        d.register(Commands.literal("wwf").then(Commands.literal("barrage").requires(s -> s.hasPermission(2)).executes(c -> {
            if (!(c.getSource().getLevel() instanceof ServerLevel level)) return 0;
            BlockPos target = BlockPos.containing(c.getSource().getPosition());
            int[][] offsets = {{0, 0}, {3, 2}, {-3, -2}};
            for (int[] offset : offsets) {
                BlockPos impact = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, target.offset(offset[0], 0, offset[1]));
                level.explode(null, impact.getX() + .5, impact.getY() + .2, impact.getZ() + .5, 2.2F, Level.ExplosionInteraction.NONE);
            }
            c.getSource().sendSuccess(() -> Component.literal("Artillery barrage fired. Terrain damage is disabled."), false); return 1;
        })));
    }
    private int addSupply(ServerLevel level, net.minecraft.commands.CommandSourceStack source, boolean blue, int amount) {
        if (level == null) return 0; SupplyData.get(level).add(blue, amount);
        source.sendSuccess(() -> Component.literal("Added " + amount + " supplies to " + (blue ? "Blue" : "Red") + " Army."), true); return 1;
    }
    private int setDepot(ServerLevel level, net.minecraft.commands.CommandSourceStack source, boolean blue) {
        if (level == null) return 0; BlockPos p = BlockPos.containing(source.getPosition());
        DepotData.get(level).add(new DepotData.Depot(p.getX(), p.getY(), p.getZ(), blue));
        source.sendSuccess(() -> Component.literal((blue ? "Blue" : "Red") + " rear depot registered at " + p.toShortString() + ". Convoys depart every 6,000 loaded ticks."), true); return 1;
    }
}
