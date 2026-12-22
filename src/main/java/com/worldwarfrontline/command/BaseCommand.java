package com.worldwarfrontline.command;

import com.mojang.brigadier.CommandDispatcher;
import com.worldwarfrontline.world.BaseData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class BaseCommand {
    @SubscribeEvent
    public void register(RegisterCommandsEvent event) {
        var root = Commands.literal("wwf").then(Commands.literal("base").requires(s -> s.hasPermission(2))
            .then(Commands.literal("set")
                .then(faction("blue", true))
                .then(faction("red", false)))
            .then(Commands.literal("list").executes(c -> {
                if (!(c.getSource().getLevel() instanceof ServerLevel level)) return 0;
                var bases = BaseData.get(level).getBases();
                c.getSource().sendSuccess(() -> Component.literal("Registered strategic bases: " + bases.size() + " | " + bases), false);
                return bases.size();
            })));
        event.getDispatcher().register(root);
    }

    private net.minecraft.commands.Commands.LiteralArgumentBuilder<CommandSourceStack> faction(String name, boolean blue) {
        return Commands.literal(name)
            .then(type("hq", blue)).then(type("barracks", blue))
            .then(type("hospital", blue)).then(type("warehouse", blue));
    }

    private net.minecraft.commands.Commands.LiteralArgumentBuilder<CommandSourceStack> type(String type, boolean blue) {
        return Commands.literal(type).executes(c -> {
            if (!(c.getSource().getLevel() instanceof ServerLevel level)) return 0;
            BlockPos pos = BlockPos.containing(c.getSource().getPosition());
            BaseData.get(level).add(new BaseData.Base(pos.getX(), pos.getY(), pos.getZ(), blue, type));
            c.getSource().sendSuccess(() -> Component.literal((blue ? "Blue " : "Red ") + type + " registered at " + pos.toShortString()), true);
            return 1;
        });
    }
}
