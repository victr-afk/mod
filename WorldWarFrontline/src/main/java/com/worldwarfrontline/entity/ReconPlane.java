package com.worldwarfrontline.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A lightweight rideable aircraft prototype; flight physics are intentionally abstracted. */
public class ReconPlane extends PathfinderMob {
    public ReconPlane(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 0.65D));
    }

    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!level().isClientSide) {
            if (getPassengers().isEmpty()) {
                player.startRiding(this);
                player.displayClientMessage(Component.literal("Recon aircraft: mounted."), true);
            } else {
                player.displayClientMessage(Component.literal("The aircraft already has a pilot."), true);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Player steering: forward/back with W/S, turn with mouse, and brake with no input. */
    @Override public void tick() {
        super.tick();
        if (!level().isClientSide && getFirstPassenger() instanceof Player driver) {
            float yaw = driver.getYRot();
            setYRot(yaw);
            yRotO = yaw;
            double radians = Math.toRadians(yaw);
            double forward = driver.zza;
            double strafe = driver.xxa;
            double vx = -Math.sin(radians) * forward + Math.cos(radians) * strafe;
            double vz =  Math.cos(radians) * forward + Math.sin(radians) * strafe;
            double vertical = driver.getDeltaMovement().y > 0.08 ? 0.10 : 0.0;
            if (driver.isShiftKeyDown()) vertical = -0.10;
            setDeltaMovement(vx * 0.32, vertical, vz * 0.32);
        } else if (!level().isClientSide && getFirstPassenger() == null) {
            setDeltaMovement(getDeltaMovement().multiply(0.82, 0.8, 0.82));
        }
    }

    @Override protected boolean canAddPassenger(net.minecraft.world.entity.Entity passenger) {
        return getPassengers().isEmpty() && super.canAddPassenger(passenger);
    }
}
