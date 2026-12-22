package com.worldwarfrontline.command;

import com.mojang.brigadier.CommandDispatcher;
import com.worldwarfrontline.registry.ModEntities;
import com.worldwarfrontline.entity.TransportTruck;
import com.worldwarfrontline.world.FrontlineData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgumentType;
import com.worldwarfrontline.world.SupplyData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class MobilizationCommand {
    @SubscribeEvent
    public void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("wwf")
            .then(Commands.literal("mobilize").executes(context -> {
                CommandSourceStack source = context.getSource();
                ServerLevel level = source.getLevel();
                if (source.getEntity() == null) return 0;
                BlockPos playerPos = BlockPos.containing(source.getPosition());
                BlockPos spawn = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, playerPos.offset(3, 0, 0));
                TransportTruck truck = ModEntities.TRANSPORT_TRUCK.get().create(level);
                if (truck == null) return 0;
                truck.moveTo(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, source.getRotation().y, 0);
                truck.dispatchToFront(FrontlineData.get(level).getFrontX());
                level.addFreshEntity(truck);
                source.sendSuccess(() -> net.minecraft.network.chat.Component.literal("Mobilization: a transport truck has arrived. Right-click it to board."), false);
                return 1;
            }))
            .then(Commands.literal("supply").executes(context -> {
                CommandSourceStack source = context.getSource();
                ServerLevel level = source.getLevel();
                SupplyData supplies = SupplyData.get(level);
                source.sendSuccess(() -> net.minecraft.network.chat.Component.literal(
                        "Army supplies | Blue: " + supplies.getBlue() + " | Red: " + supplies.getRed()
                        + " | Each front advance costs 5 supplies per army."), false);
                return 1;
            }).then(Commands.literal("add").requires(source -> source.hasPermission(2))
                .then(Commands.literal("blue").then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000)).executes(context -> {
                    ServerLevel level = context.getSource().getLevel();
                    int amount = IntegerArgumentType.getInteger(context, "amount");
                    SupplyData.get(level).add(true, amount);
                    context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("Added " + amount + " supplies to Blue Army."), true);
                    return 1;
                })))
                .then(Commands.literal("red").then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000)).executes(context -> {
                    ServerLevel level = context.getSource().getLevel();
                    int amount = IntegerArgumentType.getInteger(context, "amount");
                    SupplyData.get(level).add(false, amount);
                    context.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("Added " + amount + " supplies to Red Army."), true);
                    return 1;
                }))))
            .then(Commands.literal("depot").requires(source -> source.hasPermission(2))
                .then(Commands.literal("set")
                    .then(Commands.literal("blue").executes(context -> {
                        CommandSourceStack source = context.getSource();
                        ServerLevel level = source.getLevel();
                        BlockPos pos = BlockPos.containing(source.getPosition());
                        com.worldwarfrontline.world.DepotData.get(level).add(new com.worldwarfrontline.world.DepotData.Depot(pos.getX(), pos.getY(), pos.getZ(), true));
                        source.sendSuccess(() -> net.minecraft.network.chat.Component.literal("Blue rear depot registered at " + pos.toShortString() + ". Convoys depart every 6,000 loaded ticks."), true);
                        return 1;
                    }))
                    .then(Commands.literal("red").executes(context -> {
                        CommandSourceStack source = context.getSource();
                        ServerLevel level = source.getLevel();
                        BlockPos pos = BlockPos.containing(source.getPosition());
                        com.worldwarfrontline.world.DepotData.get(level).add(new com.worldwarfrontline.world.DepotData.Depot(pos.getX(), pos.getY(), pos.getZ(), false));
                        source.sendSuccess(() -> net.minecraft.network.chat.Component.literal("Red rear depot registered at " + pos.toShortString() + ". Convoys depart every 6,000 loaded ticks."), true);
                        return 1;
                    })))
                .then(Commands.literal("list").executes(context -> {
                    CommandSourceStack source = context.getSource();
                    ServerLevel level = source.getLevel();
                    var depots = com.worldwarfrontline.world.DepotData.get(level).getDepots();
                    source.sendSuccess(() -> net.minecraft.network.chat.Component.literal("Registered depots: " + depots.size() + " | " + depots), false);
                    return depots.size();
                })))
            .then(Commands.literal("barrage").requires(source -> source.hasPermission(2)).executes(context -> {
                CommandSourceStack source = context.getSource();
                ServerLevel level = source.getLevel();
                BlockPos target = BlockPos.containing(source.getPosition());
                // Gameplay-only artillery effect: damages entities but deliberately leaves blocks intact.
                double[][] offsets = {{0, 0}, {3, 2}, {-3, -2}};
                for (double[] offset : offsets) {
                    BlockPos impact = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                            target.offset((int) offset[0], 0, (int) offset[1]));
                    level.explode(null, impact.getX() + 0.5, impact.getY() + 0.2, impact.getZ() + 0.5,
                            2.2F, Level.ExplosionInteraction.NONE);
                }
                source.sendSuccess(() -> net.minecraft.network.chat.Component.literal("Artillery barrage fired. Terrain damage is disabled."), false);
                return 1;
            })));
    }
}
