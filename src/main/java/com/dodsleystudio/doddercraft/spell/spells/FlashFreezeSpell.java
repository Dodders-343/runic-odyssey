package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.entity.util.IceMeltScheduler;
import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.SpellDomain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FlashFreezeSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 10; // Half second cooldown
    private static final int CASTING_TIME = 0;


    @Override
    public void cast(ServerLevel level, Player player, int power) {
        Vec3 origin = player.position();
        Vec3 look = player.getLookAngle(); // continuous direction, not snapped to Direction enum
        // Flatten to horizontal plane so pitch doesn't affect the cone shape
        Vec3 lookFlat = new Vec3(look.x, 0, look.z).normalize();

        double range = 6.0 + power * 0.5; // tune per power level
        double coneHalfAngleDeg = 40.0;    // total cone width = 80 degrees
        double coneHalfAngleCos = Math.cos(Math.toRadians(coneHalfAngleDeg));

        BlockPos center = player.blockPosition();
        int r = (int) Math.ceil(range);

        //
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-r, -1, -r), center.offset(r, 1, r))) {
            double dx = pos.getX() + 0.5 - origin.x;
            double dz = pos.getZ() + 0.5 - origin.z;
            double distSq = dx * dx + dz * dz;
            if (distSq > range * range || distSq < 0.01) continue;

            Vec3 toBlock = new Vec3(dx, 0, dz).normalize();
            double dot = toBlock.dot(lookFlat); // cosine of angle between vectors

            if (dot >= coneHalfAngleCos) {
                applyFrostEffect(level, pos.immutable());
            }

            level.sendParticles(ParticleTypes.SNOWFLAKE,
                    pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 10, 0.5, 1.0, 0.5, 0.05);
        }

        // Hit entities in the same cone
        AABB searchBox = new AABB(origin.subtract(range, 2, range), origin.add(range, 2, range));
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, searchBox,
                e -> e != player)) {
            Vec3 toEntity = target.position().subtract(origin);
            Vec3 flat = new Vec3(toEntity.x, 0, toEntity.z);
            if (flat.lengthSqr() < 0.01 || flat.lengthSqr() > range * range) continue;
            double dot = flat.normalize().dot(lookFlat);
            if (dot >= coneHalfAngleCos) {
                applyFrostEffectToEntity(level, target, power);
            }
        }
    }
    @Override
    public int getCost(int power) {
        return COST * power;
    }

    @Override
    public int getCooldown(int power) {
        return COOLDOWN;
    }

    @Override
    public int getCastingTime(int power) {
        return CASTING_TIME;
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Flash Freeze").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.FROST;
    }

    private void applyFrostEffect(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() == Blocks.WATER || state.getFluidState().is(Fluids.WATER))) {
            return;
        }

        level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());

        boolean naturalIceBiome = level.getBiome(pos).value().shouldFreeze(level, pos, false);
        if (!naturalIceBiome) {
            IceMeltScheduler.trackIce(level, pos);
        }
    }

    private void applyFrostEffectToEntity(ServerLevel level, LivingEntity target, int power) {
        if (!target.canFreeze()) return;

        target.hurt(level.damageSources().freeze(), 1.0F);

        // Power scales freeze buildup: higher power pushes the entity further toward "fully frozen"
        int ticksToAdd = 20 + (power * 15); // power 1 -> 35 ticks, power 8 -> 140 ticks (max freeze threshold for most entities)
        int newTicks = Math.min(target.getTicksFrozen() + ticksToAdd, target.getTicksRequiredToFreeze());
        target.setTicksFrozen(newTicks);

        // Slowness scales gently with power too, capped so it doesn't spiral
        int slowDuration = 40 + (power * 10);
        int slowAmplifier = Math.min(1 + power / 3, 4);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowDuration, slowAmplifier));
    }
}
