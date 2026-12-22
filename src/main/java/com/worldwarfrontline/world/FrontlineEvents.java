package com.worldwarfrontline.world;

import com.worldwarfrontline.registry.ModEntities;
import com.worldwarfrontline.entity.FrontlineSoldier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class FrontlineEvents {
    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;
        SupplyData supplies = SupplyData.get(level);
        supplies.tickReplenishment();
        CommandData commands = CommandData.get(level);
        if (commands.tickAndShouldDecide()) {
            commands.decide(level, FrontlineData.get(level).getFrontX());
        }
        BaseData bases = BaseData.get(level);
        if (bases.tickAndShouldProcess()) bases.process(level);
        DepotData depots = DepotData.get(level);
        if (depots.tickDelivery()) {
            int front = FrontlineData.get(level).getFrontX();
            for (DepotData.Depot depot : depots.getDepots()) {
                com.worldwarfrontline.entity.TransportTruck truck = ModEntities.TRANSPORT_TRUCK.get().create(level);
                if (truck == null) continue;
                truck.moveTo(depot.x() + 0.5, depot.y(), depot.z() + 0.5, 0, 0);
                truck.dispatchSupplyToFront(front + (depot.blue() ? -4 : 4), depot.blue());
                level.addFreshEntity(truck);
            }
        }
        FrontlineData data = FrontlineData.get(level);
        if (data.markInitialForcesDeployed()) {
            // Seed both armies once so the strategic AI can begin operating in a fresh world.
            spawnInitialSquad(level, -10, true);
            spawnInitialSquad(level, 10, false);

            // One-time automatic campaign setup: rear depots and settlements on both sides.
            BlockPos blueDepot = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(-96, 0, 0));
            BlockPos redDepot = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(96, 0, 0));
            DepotData.get(level).add(new DepotData.Depot(blueDepot.getX(), blueDepot.getY(), blueDepot.getZ(), true));
            DepotData.get(level).add(new DepotData.Depot(redDepot.getX(), redDepot.getY(), redDepot.getZ(), false));
            BlockPos blueVillage = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(-64, 0, 12));
            BlockPos redVillage = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(64, 0, -12));
            VillageData.get(level).register("Bluefield", blueVillage, 24);
            VillageData.get(level).register("Redfield", redVillage, 24);
            TrenchBuilder.buildLine(level, -10, 0, 24);
            TrenchBuilder.buildLine(level, 10, 0, 24);
        }
        VillageData.get(level).tick(level, data.getFrontX());
        if (data.tickAndShouldAdvance()) {
            // A push requires fuel, ammunition and food from both rear areas.
            int cost = CommanderAI.advanceCost(commands.getBlueOrder(), commands.getRedOrder());
            if (cost < 0 || !supplies.consumeForBoth(cost)) return;
            data.advance();
            int frontX = data.getFrontX();
            // Update five independently moving sectors after the strategic front advances.
            SectorFrontData.get(level).advance(level, frontX, 1);
            // Defensive lines are built on both sides of the current contact line.
            TrenchBuilder.buildLine(level, frontX - 10, 0, 24);
            TrenchBuilder.buildLine(level, frontX + 10, 0, 24);
            spawnSquadIfNeeded(level, frontX, true);
            spawnSquadIfNeeded(level, frontX, false);
            spawnCiviliansAndEvacuate(level, frontX);
            String victor = CapitalData.get(level).checkVictory(frontX);
            if (!victor.isEmpty()) {
                level.getServer().getPlayerList().broadcastSystemMessage(
                    net.minecraft.network.chat.Component.literal("[WWF] " + victor + " ARMY CAPTURED THE ENEMY CAPITAL. CAMPAIGN WON!"), false);
            }
        }
    }

    private void spawnCiviliansAndEvacuate(ServerLevel level, int frontX) {
        // Civilians appear behind the active line and flee toward a safe area when troops approach.
        if (level.getEntitiesOfClass(com.worldwarfrontline.entity.Civilian.class,
                new AABB(frontX - 40, level.getMinBuildHeight(), -40, frontX + 40, level.getMaxBuildHeight(), 40)).size() < 8) {
            for (int i = 0; i < 2; i++) {
                int x = frontX + level.random.nextInt(61) - 30;
                int z = level.random.nextInt(41) - 20;
                BlockPos ground = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
                com.worldwarfrontline.entity.Civilian civilian = ModEntities.CIVILIAN.get().create(level);
                if (civilian != null) {
                    civilian.moveTo(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
                    level.addFreshEntity(civilian);
                }
            }
        }
        for (com.worldwarfrontline.entity.Civilian civilian : level.getEntitiesOfClass(com.worldwarfrontline.entity.Civilian.class,
                new AABB(frontX - 28, level.getMinBuildHeight(), -48, frontX + 28, level.getMaxBuildHeight(), 48))) {
            boolean danger = !level.getEntitiesOfClass(FrontlineSoldier.class, civilian.getBoundingBox().inflate(20.0D),
                    soldier -> soldier.isAlive()).isEmpty();
            if (danger) {
                BlockPos safe = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        new BlockPos(frontX + 80, 0, (int)civilian.getZ() + 30));
                civilian.beginEvacuation(new net.minecraft.world.phys.Vec3(safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5));
            }
        }
    }

    private void spawnInitialSquad(ServerLevel level, int centerX, boolean blue) {
        for (int i = 0; i < 4; i++) {
            int x = centerX + level.random.nextInt(9) - 4;
            int z = level.random.nextInt(17) - 8;
            BlockPos ground = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            FrontlineSoldier soldier = ModEntities.FRONTLINE_SOLDIER.get().create(level);
            if (soldier == null) continue;
            soldier.setBlueFaction(blue);
            soldier.moveTo(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
            level.addFreshEntity(soldier);
        }
    }

    private void spawnSquadIfNeeded(ServerLevel level, int frontX, boolean blue) {
        BlockPos center = new BlockPos(frontX + (blue ? -10 : 10), 0, 0);
        AABB area = new AABB(center).inflate(48, 24, 48);
        if (level.getEntitiesOfClass(FrontlineSoldier.class, area).size() >= 12) return;
        for (int i = 0; i < 2; i++) {
            int x = frontX + (blue ? -10 : 10) + level.random.nextInt(13) - 6;
            int z = level.random.nextInt(25) - 12;
            BlockPos ground = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            FrontlineSoldier soldier = ModEntities.FRONTLINE_SOLDIER.get().create(level);
            if (soldier == null) continue;
            soldier.setBlueFaction(blue);
            soldier.moveTo(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
            level.addFreshEntity(soldier);
        }
    }
}
