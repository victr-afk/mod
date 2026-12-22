package com.worldwarfrontline.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class FrontlineSoldier extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> BLUE_FACTION = SynchedEntityData.defineId(FrontlineSoldier.class, EntityDataSerializers.BOOLEAN);

    public FrontlineSoldier(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 24.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.27D).add(Attributes.ATTACK_DAMAGE, 3.0D)
            .add(Attributes.FOLLOW_RANGE, 32.0D).add(Attributes.ARMOR, 2.0D);
    }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(BLUE_FACTION, false);
    }

    public boolean isBlueFaction() { return this.entityData.get(BLUE_FACTION); }
    public void setBlueFaction(boolean blue) { this.entityData.set(BLUE_FACTION, blue); }

    @Override protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.75D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, FrontlineSoldier.class, 10, true, false,
            target -> target instanceof FrontlineSoldier other && other.isAlive() && other.isBlueFaction() != this.isBlueFaction()));
    }


    @Override
    public void tick() {
        super.tick();
        // A badly wounded soldier tries to fall back instead of fighting to the last hit point.
        if (!this.level().isClientSide && this.tickCount % 20 == 0
                && this.getHealth() <= this.getMaxHealth() * 0.30F) {
            FrontlineSoldier enemy = this.level().getEntitiesOfClass(FrontlineSoldier.class,
                    this.getBoundingBox().inflate(10.0D), other -> other.isAlive()
                            && other.isBlueFaction() != this.isBlueFaction())
                    .stream().findFirst().orElse(null);
            if (enemy != null) {
                Vec3 away = this.position().subtract(enemy.position()).normalize();
                if (away.lengthSqr() > 0.01D) {
                    Vec3 fallback = this.position().add(away.scale(8.0D));
                    this.getNavigation().moveTo(fallback.x, fallback.y, fallback.z, 1.15D);
                }
            }
        }
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("BlueFaction", isBlueFaction());
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setBlueFaction(tag.getBoolean("BlueFaction"));
    }
}
