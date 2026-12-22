package com.worldwarfrontline.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

/** Builds a simple defensive trench line from vanilla terrain blocks. */
public final class TrenchBuilder {
    private TrenchBuilder() {}

    public static void buildLine(ServerLevel level, int x, int centerZ, int halfLength) {
        for (int z = centerZ - halfLength; z <= centerZ + halfLength; z++) {
            BlockPos surface = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            if (!level.isLoaded(surface)) continue;
            int y = surface.getY();

            // Keep the trench narrow and avoid replacing containers or other block entities.
            BlockPos head = new BlockPos(x, y, z);
            BlockPos feet = head.below();
            if (!level.getBlockState(head).isAir() && !level.getBlockState(head).canBeReplaced()) continue;
            if (level.getBlockState(feet).hasBlockEntity()) continue;

            level.setBlock(head, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(feet, Blocks.AIR.defaultBlockState(), 3);

            // Low earthen parapets on both sides provide visible cover.
            for (int side : new int[]{-1, 1}) {
                BlockPos bank = new BlockPos(x + side, y - 1, z);
                if (level.isLoaded(bank) && level.getBlockState(bank).isAir()) {
                    level.setBlock(bank, Blocks.DIRT.defaultBlockState(), 3);
                }
            }
        }
    }
}
