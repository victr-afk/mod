package com.worldwarfrontline.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A simple hitscan-like-feeling rifle implemented with a fast vanilla arrow projectile. */
public class RifleItem extends Item {
    private final double damage;
    private final float velocity;
    private final int cooldown;

    public RifleItem(Properties properties, double damage, float velocity, int cooldown) {
        super(properties);
        this.damage = damage;
        this.velocity = velocity;
        this.cooldown = cooldown;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Arrow bullet = new Arrow(level, player);
            bullet.setBaseDamage(damage);
            bullet.setKnockback(0);
            bullet.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            bullet.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, velocity, 0.35F);
            level.addFreshEntity(bullet);
            player.getCooldowns().addCooldown(this, cooldown);
            player.getItemInHand(hand).hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
