package com.dodsleystudio.runicodyssey.spell.common;

import com.dodsleystudio.runicodyssey.registry.ModDataComponents;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellTarget;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class SpellUtil {
    public static int determinePower(ItemStack stack) {
        Integer powerValue = stack.get(ModDataComponents.POWER.get());
        return powerValue != null ? powerValue : 1;
    }

    public static int determineCost(ItemStack stack, Spell spell, int power) {
        Integer override = stack.get(ModDataComponents.COST_OVERRIDE.get());
        return override != null ? override : spell.getCost(power);
    }

    public static int determineCastingTime(ItemStack stack, Spell spell, int power) {
        Integer override = stack.get(ModDataComponents.CASTING_TIME_OVERRIDE.get());
        return override != null ? override : spell.getCastingTime(power);
    }

    public static double determineTargetingRange(Spell spell, int power) {
        return spell.getTargetingRange(power);
    }

    public static void postCastEffects(ItemStack stack, Player player, InteractionHand hand, Spell spell, int power) {
        if (Boolean.TRUE.equals(stack.get(ModDataComponents.CONSUME_ON_CAST.get()))) {
            player.getItemInHand(hand).shrink(1);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCooldowns().addCooldown(stack.getItem(), spell.getCooldown(power));
        }
    }

    public static Vec3 getHandPosition(Player player) {
        Vec3 eye = player.getEyePosition();
        double scale = CastVisualUtil.scaleOf(player);

        Vec3 look = player.getViewVector(1.0F);
        Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();

        double side = (player.getUsedItemHand() == InteractionHand.MAIN_HAND ? 0.35D : -0.35D) * scale;

        return eye
                .add(look.scale(0.15D * scale))
                .add(right.scale(side))
                .add(0, -0.35D * scale, 0);
    }

    // Unlike findTargetEntity this is a real ray: an entity behind a wall can't be hit, and failing to hit anything is null
    public static @Nullable SpellTarget findTarget(Player player, double range) {
        return findTarget(player, range, true);
    }

    // With hitEntities false the ray passes through living entities and only ever lands on a block
    public static @Nullable SpellTarget findTarget(Player player, double range, boolean hitEntities) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eyePos.add(look.scale(range));

        BlockHitResult blockHit = player.level().clip(
                new ClipContext(eyePos, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double blockDistance = blockHit.getType() == HitResult.Type.MISS
                ? range * range
                : eyePos.distanceToSqr(blockHit.getLocation());

        EntityHitResult entityHit = !hitEntities ? null : ProjectileUtil.getEntityHitResult(
                player,
                eyePos,
                end,
                player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.0D),
                entity -> entity instanceof LivingEntity && entity.isAlive() && entity != player,
                range * range
        );

        if (entityHit != null && eyePos.distanceToSqr(entityHit.getLocation()) <= blockDistance) {
            return new SpellTarget((LivingEntity) entityHit.getEntity(), entityHit.getEntity().position());
        }
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            return new SpellTarget(null, blockHit.getLocation(), blockHit.getDirection());
        }
        return null;
    }

    public static @Nullable LivingEntity findTargetEntity(Player player, double range) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = eyePos.add(look.scale(range));

        AABB searchBox = player.getBoundingBox()
                .expandTowards(look.scale(range))
                .inflate(1.0D);

        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                player,
                eyePos,
                end,
                searchBox,
                entity -> entity instanceof LivingEntity
                        && entity.isAlive()
                        && entity != player,
                range * range
        );

        return hit != null ? (LivingEntity) hit.getEntity() : null;
    }
}
