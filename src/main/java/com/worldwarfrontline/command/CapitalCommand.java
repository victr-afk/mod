package com.worldwarfrontline.command;

import com.worldwarfrontline.world.CapitalData;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CapitalCommand {
    @SubscribeEvent public void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("wwf").then(Commands.literal("capital")
            .then(Commands.literal("set").requires(s -> s.hasPermission(2))
                .then(Commands.literal("blue").executes(c -> set(c.getSource().getLevel() instanceof ServerLevel l ? l : null, c.getSource(), true)))
                .then(Commands.literal("red").executes(c -> set(c.getSource().getLevel() instanceof ServerLevel l ? l : null, c.getSource(), false))))
            .then(Commands.literal("status").executes(c -> {
                if (!(c.getSource().getLevel() instanceof ServerLevel level)) return 0;
                CapitalData d = CapitalData.get(level);
                c.getSource().sendSuccess(() -> Component.literal("Blue capital: " + show(d.getBlue()) + " | Red capital: " + show(d.getRed()) + " | Victor: " + (d.getVictor().isEmpty() ? "none" : d.getVictor())), false);
                return 1;
            }))));
    }
    private int set(ServerLevel level, net.minecraft.commands.CommandSourceStack source, boolean blue) {
        if (level == null) return 0;
        BlockPos pos = BlockPos.containing(source.getPosition());
        CapitalData.get(level).set(blue, blue ? "Blue Capital" : "Red Capital", pos);
        source.sendSuccess(() -> Component.literal((blue ? "Blue" : "Red") + " capital registered at " + pos.toShortString()), true);
        return 1;
    }
    private static String show(CapitalData.Capital c) { return c.configured() ? c.name() + " @ " + c.x() + "," + c.y() + "," + c.z() : c.name() + " (default coordinate " + c.x() + ", " + c.z() + "; not registered)"; }
}
