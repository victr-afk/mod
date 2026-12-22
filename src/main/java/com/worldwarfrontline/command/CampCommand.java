package com.worldwarfrontline.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.worldwarfrontline.entity.Civilian;
import com.worldwarfrontline.registry.ModEntities;
import com.worldwarfrontline.world.CampData;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CampCommand {
    @SubscribeEvent
    public void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("wwf")
            .then(Commands.literal("camp").requires(s -> s.hasPermission(2))
                .then(Commands.literal("create")
                    .then(Commands.argument("name", StringArgumentType.word())
                        .then(Commands.argument("capacity", IntegerArgumentType.integer(1, 5000))
                            .executes(c -> create(c.getSource().getLevel() instanceof ServerLevel l ? l : null,
                                c.getSource(), StringArgumentType.getString(c, "name"), IntegerArgumentType.getInteger(c, "capacity"))))))
                .then(Commands.literal("build")
                    .then(Commands.argument("name", StringArgumentType.word())
                        .executes(c -> build(c.getSource().getLevel() instanceof ServerLevel l ? l : null,
                            c.getSource(), StringArgumentType.getString(c, "name")))))
                .then(Commands.literal("spawn")
                    .then(Commands.argument("name", StringArgumentType.word())
                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 64))
                            .executes(c -> spawn(c.getSource().getLevel() instanceof ServerLevel l ? l : null,
                                c.getSource(), StringArgumentType.getString(c, "name"), IntegerArgumentType.getInteger(c, "count"))))))
                .then(Commands.literal("list").executes(c -> list(c.getSource().getLevel() instanceof ServerLevel l ? l : null, c.getSource())))));
    }

    private int create(ServerLevel level, net.minecraft.commands.CommandSourceStack source, String name, int capacity) {
        if (level == null) return 0;
        BlockPos pos = BlockPos.containing(source.getPosition()).below();
        CampData.get(level).add(new CampData.Camp(name, pos.getX(), pos.getY(), pos.getZ(), capacity));
        source.sendSuccess(() -> Component.literal("Relief camp '" + name + "' registered at " + pos.toShortString() + " (capacity " + capacity + ")."), true);
        return 1;
    }

    private int build(ServerLevel level, net.minecraft.commands.CommandSourceStack source, String name) {
        if (level == null) return 0;
        CampData.Camp camp = CampData.get(level).find(name);
        if (camp == null) { source.sendFailure(Component.literal("Unknown camp. Use /wwf camp create <name> <capacity>.")); return 0; }
        BlockPos origin = new BlockPos(camp.x(), camp.y(), camp.z());
        // Clear, compact camp footprint and build two simple canvas shelters.
        for (int x = -6; x <= 6; x++) for (int z = -5; z <= 5; z++) {
            level.setBlock(origin.offset(x, 0, z), Blocks.COARSE_DIRT.defaultBlockState(), 3);
        }
        buildTent(level, origin.offset(-3, 0, -1));
        buildTent(level, origin.offset(3, 0, -1));
        // Small medical station: white walls with a red cross on the front.
        for (int x = -1; x <= 1; x++) for (int y = 1; y <= 3; y++) {
            level.setBlock(origin.offset(x, y, 4), Blocks.WHITE_WOOL.defaultBlockState(), 3);
        }
        level.setBlock(origin.offset(0, 2, 4), Blocks.RED_WOOL.defaultBlockState(), 3);
        level.setBlock(origin.offset(0, 1, 4), Blocks.RED_WOOL.defaultBlockState(), 3);
        level.setBlock(origin.offset(0, 3, 4), Blocks.RED_WOOL.defaultBlockState(), 3);
        level.setBlock(origin.offset(-1, 2, 4), Blocks.RED_WOOL.defaultBlockState(), 3);
        level.setBlock(origin.offset(1, 2, 4), Blocks.RED_WOOL.defaultBlockState(), 3);
        level.setBlock(origin.offset(0, 1, 3), Blocks.OAK_DOOR.defaultBlockState(), 3);
        level.setBlock(origin.offset(-5, 1, 4), Blocks.LANTERN.defaultBlockState(), 3);
        level.setBlock(origin.offset(5, 1, 4), Blocks.LANTERN.defaultBlockState(), 3);
        level.setBlock(origin.offset(0, 1, -4), Blocks.CHEST.defaultBlockState(), 3);
        source.sendSuccess(() -> Component.literal("Built relief camp '" + name + "': two shelters, medical post, supply chest and lights."), true);
        return 1;
    }

    private void buildTent(ServerLevel level, BlockPos p) {
        for (int x = -2; x <= 2; x++) {
            level.setBlock(p.offset(x, 0, 0), Blocks.OAK_PLANKS.defaultBlockState(), 3);
            level.setBlock(p.offset(x, 1, -1), Blocks.WHITE_WOOL.defaultBlockState(), 3);
            level.setBlock(p.offset(x, 1, 1), Blocks.WHITE_WOOL.defaultBlockState(), 3);
        }
        for (int x = -1; x <= 1; x++) level.setBlock(p.offset(x, 2, 0), Blocks.WHITE_WOOL.defaultBlockState(), 3);
        level.setBlock(p.offset(-2, 1, 0), Blocks.OAK_FENCE.defaultBlockState(), 3);
        level.setBlock(p.offset(2, 1, 0), Blocks.OAK_FENCE.defaultBlockState(), 3);
        level.setBlock(p.offset(0, 1, 0), Blocks.WHITE_BED.defaultBlockState(), 3);
    }

    private int spawn(ServerLevel level, net.minecraft.commands.CommandSourceStack source, String name, int count) {
        if (level == null) return 0;
        CampData.Camp camp = CampData.get(level).find(name);
        if (camp == null) { source.sendFailure(Component.literal("Unknown camp.")); return 0; }
        int current = level.getEntitiesOfClass(Civilian.class,
            new net.minecraft.world.phys.AABB(camp.x() - 24, camp.y() - 8, camp.z() - 24, camp.x() + 24, camp.y() + 12, camp.z() + 24)).size();
        int allowed = Math.min(count, Math.max(0, camp.capacity() - current));
        int spawned = 0;
        for (int i = 0; i < allowed; i++) {
            Civilian civilian = ModEntities.CIVILIAN.get().create(level);
            if (civilian == null) continue;
            int x = camp.x() + level.random.nextInt(13) - 6;
            int z = camp.z() + level.random.nextInt(11) - 5;
            BlockPos ground = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            civilian.moveTo(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
            civilian.setCampHome(new BlockPos(camp.x(), camp.y() + 1, camp.z()));
            if (level.addFreshEntity(civilian)) spawned++;
        }
        int finalSpawned = spawned;
        source.sendSuccess(() -> Component.literal("Spawned " + finalSpawned + " camp residents. Current capacity " + (current + finalSpawned) + "/" + camp.capacity() + "."), false);
        return spawned;
    }

    private int list(ServerLevel level, net.minecraft.commands.CommandSourceStack source) {
        if (level == null) return 0;
        var camps = CampData.get(level).getCamps();
        if (camps.isEmpty()) source.sendSuccess(() -> Component.literal("No relief camps registered."), false);
        for (CampData.Camp camp : camps) source.sendSuccess(() -> Component.literal(camp.name() + " | capacity=" + camp.capacity() + " | " + camp.x() + "," + camp.y() + "," + camp.z()), false);
        return camps.size();
    }
}
