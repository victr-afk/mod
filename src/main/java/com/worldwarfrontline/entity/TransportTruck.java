package com.worldwarfrontline.entity;

import com.worldwarfrontline.world.FrontlineData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public class TransportTruck extends PathfinderMob {
    private int destinationX;
    private boolean dispatched;
    private boolean supplyDelivery;
    private boolean blueDelivery;
    private int destinationZ;
    private int destinationY;
    private boolean evacuationConvoy;

    public TransportTruck(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 45.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D).add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    public void dispatchToFront(int frontX) {
        this.destinationX = frontX;
        this.dispatched = true;
    }

    public void dispatchSupplyToFront(int frontX, boolean blueFaction) {
        this.destinationX = frontX; this.dispatched = true; this.supplyDelivery = true; this.blueDelivery = blueFaction;
    }

    /** Sends this truck away from a threatened settlement as a civilian evacuation bus. */
    public void dispatchEvacuation(int safeX, int safeY, int safeZ) {
        this.destinationX = safeX;
        this.destinationY = safeY;
        this.destinationZ = safeZ;
        this.dispatched = true;
        this.evacuationConvoy = true;
    }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide || !dispatched || !(level() instanceof ServerLevel server)) return;
        if (tickCount % 10 != 0) return;

        double targetY = evacuationConvoy ? destinationY : getY();
        double dx = getX() - (destinationX + 0.5D);
        double dz = evacuationConvoy ? getZ() - (destinationZ + 0.5D) : 0.0D;
        if (dx * dx + dz * dz < 25.0D) {
            getNavigation().stop();
            if (evacuationConvoy) unloadEvacuees();
            dispatched = false;
            if (supplyDelivery) {
                com.worldwarfrontline.world.SupplyData.get(server).add(blueDelivery, 15);
                supplyDelivery = false;
                server.getServer().getPlayerList().broadcastSystemMessage(Component.literal((blueDelivery ? "Blue" : "Red") + " supply convoy delivered 15 supplies."), false);
            }
            if (evacuationConvoy) {
                server.getServer().getPlayerList().broadcastSystemMessage(Component.literal("[WWF] Civilian evacuation convoy reached a safe area."), false);
                discard();
            }
        } else {
            getNavigation().moveTo(destinationX + 0.5D, targetY, evacuationConvoy ? destinationZ + 0.5D : getZ(), 1.15D);
        }
    }

    private void unloadEvacuees() {
        int index = 0;
        for (net.minecraft.world.entity.Entity passenger : java.util.List.copyOf(getPassengers())) {
            passenger.stopRiding();
            double angle = index++ * (Math.PI / 3.0D);
            double x = getX() + Math.cos(angle) * 3.0D;
            double z = getZ() + Math.sin(angle) * 3.0D;
            BlockPos ground = level().getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos((int)Math.floor(x), 0, (int)Math.floor(z)));
            passenger.teleportTo(x, ground.getY(), z);
            if (passenger instanceof Civilian civilian) civilian.finishEvacuation();
        }
    }

    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!level().isClientSide) {
            if (getPassengers().isEmpty()) {
                player.startRiding(this);
                player.displayClientMessage(Component.literal("Transport truck: you are being sent to the frontline."), true);
            } else {
                player.displayClientMessage(Component.literal("The truck is occupied."), true);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override public boolean isVehicle() { return true; }

    @Override public int getMaxPassengers() { return 7; }

    @Override protected boolean canAddPassenger(net.minecraft.world.entity.Entity passenger) {
        return getPassengers().size() < getMaxPassengers();
    }
}
