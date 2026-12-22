package com.worldwarfrontline.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

public class Civilian extends PathfinderMob {
    private boolean evacuating;
    private Vec3 evacuationPoint;
    private BlockPos campHome;

    public Civilian(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D).add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, FrontlineSoldier.class, 18.0F, 1.15D, 1.35D));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.65D));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    public void setCampHome(BlockPos home) { this.campHome = home.immutable(); }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (campHome != null) { tag.putInt("CampHomeX", campHome.getX()); tag.putInt("CampHomeY", campHome.getY()); tag.putInt("CampHomeZ", campHome.getZ()); tag.putBoolean("HasCampHome", true); }
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getBoolean("HasCampHome")) campHome = new BlockPos(tag.getInt("CampHomeX"), tag.getInt("CampHomeY"), tag.getInt("CampHomeZ"));
    }

    public void beginEvacuation(Vec3 safePoint) {
        this.evacuating = true;
        this.evacuationPoint = safePoint;
    }

    /** Called after the civilian has been unloaded at the evacuation camp. */
    public void finishEvacuation() {
        this.evacuating = false;
        this.evacuationPoint = null;
        this.getNavigation().stop();
    }

    @Override public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        if (!evacuating && campHome != null && this.tickCount % 100 == 0 && this.distanceToSqr(campHome.getX() + 0.5, campHome.getY(), campHome.getZ() + 0.5) > 324.0D) {
            this.getNavigation().moveTo(campHome.getX() + 0.5, campHome.getY(), campHome.getZ() + 0.5, 0.8D);
        }
        if (!evacuating || evacuationPoint == null) return;
        if (this.tickCount % 10 == 0) {
            this.getNavigation().moveTo(evacuationPoint.x, evacuationPoint.y, evacuationPoint.z, 1.2D);
            if (this.position().distanceToSqr(evacuationPoint) < 9.0D) this.discard();
        }
    }

    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide && hand == InteractionHand.MAIN_HAND) {
            player.displayClientMessage(Component.literal("Civilian: I need to get somewhere safe!"), true);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }
}
