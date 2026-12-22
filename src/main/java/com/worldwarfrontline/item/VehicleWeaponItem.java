package com.worldwarfrontline.item;

import com.worldwarfrontline.entity.ReconPlane;
import com.worldwarfrontline.entity.TankVehicle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Vehicle-only arcade weapon. Explosions damage entities but do not break terrain. */
public class VehicleWeaponItem extends Item {
    public enum WeaponType { TANK_SHELL, AIRCRAFT_BOMB }
    private final WeaponType type;
    private final float radius;
    private final int cooldown;

    public VehicleWeaponItem(Properties properties, WeaponType type, float radius, int cooldown) {
        super(properties);
        this.type = type;
        this.radius = radius;
        this.cooldown = cooldown;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean correctVehicle = type == WeaponType.TANK_SHELL
                ? player.getVehicle() instanceof TankVehicle
                : player.getVehicle() instanceof ReconPlane;
        if (!correctVehicle) {
            if (!level.isClientSide) player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(type == WeaponType.TANK_SHELL
                            ? "Mount a tank to use the cannon shell." : "Mount an aircraft to drop the bomb."), true);
            return InteractionResultHolder.fail(stack);
        }
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);

        if (!level.isClientSide) {
            Vec3 origin;
            Vec3 target;
            if (type == WeaponType.TANK_SHELL) {
                origin = player.getEyePosition();
                target = origin.add(player.getLookAngle().scale(64.0D));
                BlockHitResult hit = level.clip(new ClipContext(origin, target,
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
                target = hit.getType() == BlockHitResult.Type.MISS ? target : hit.getLocation();
            } else {
                origin = player.getVehicle().position().add(0.0D, -0.5D, 0.0D);
                target = origin.add(0.0D, -48.0D, 0.0D);
                BlockHitResult hit = level.clip(new ClipContext(origin, target,
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player.getVehicle()));
                target = hit.getType() == BlockHitResult.Type.MISS ? target : hit.getLocation();
            }
            BlockPos pos = BlockPos.containing(target);
            if (level.hasChunkAt(pos)) {
                level.explode(player, target.x, target.y, target.z, radius, Level.ExplosionInteraction.NONE);
                player.getCooldowns().addCooldown(this, cooldown);
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
