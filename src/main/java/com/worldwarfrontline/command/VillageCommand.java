package com.worldwarfrontline.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.worldwarfrontline.world.VillageData;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class VillageCommand {
    @SubscribeEvent
    public void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("wwf")
            .then(Commands.literal("village").requires(s -> s.hasPermission(2))
                .then(Commands.literal("register")
                    .then(Commands.argument("name", StringArgumentType.word())
                        .executes(c -> register(c.getSource().getLevel() instanceof ServerLevel l ? l : null,
                            c.getSource(), StringArgumentType.getString(c, "name"), 24))
                        .then(Commands.argument("population", IntegerArgumentType.integer(0, 10000))
                            .executes(c -> register(c.getSource().getLevel() instanceof ServerLevel l ? l : null,
                                c.getSource(), StringArgumentType.getString(c, "name"), IntegerArgumentType.getInteger(c, "population"))))))
                .then(Commands.literal("list").executes(c -> {
                    if (!(c.getSource().getLevel() instanceof ServerLevel level)) return 0;
                    var villages = VillageData.get(level).getVillages();
                    if (villages.isEmpty()) c.getSource().sendSuccess(() -> Component.literal("No villages registered. Use /wwf village register <name> [population]."), false);
                    for (var v : villages) c.getSource().sendSuccess(() -> Component.literal(v.name() + " | population=" + v.population() + " | owner=" + (v.owner() == 1 ? "BLUE" : v.owner() == -1 ? "RED" : "CONTESTED") + " | evacuating=" + v.evacuating() + " | " + v.x() + ", " + v.y() + ", " + v.z()), false);
                    return villages.size();
                }))));
    }

    private int register(ServerLevel level, net.minecraft.commands.CommandSourceStack source, String name, int population) {
        if (level == null) return 0;
        BlockPos pos = BlockPos.containing(source.getPosition());
        VillageData.get(level).register(name, pos, population);
        source.sendSuccess(() -> Component.literal("Registered strategic settlement '" + name + "' at " + pos.toShortString() + " with population " + population + "."), true);
        return 1;
    }
}
