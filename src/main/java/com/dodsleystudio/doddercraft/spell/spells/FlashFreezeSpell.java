package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.spell.events.SpellIceEventScheduler;
import com.dodsleystudio.doddercraft.spell.ModEffects;
import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.SpellDomain;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import com.dodsleystudio.doddercraft.spell.util.SpellUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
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
    private static final int CASTING_TIME = 10;


    @Override
    public void cast(ServerLevel level, Player player, int power) {
        Vec3 origin = player.position().add(0, player.getBbHeight() * 0.5, 0);
        Vec3 look = player.getLookAngle().normalize(); // full 3D direction, pitch included

        double range = 6.0 + power * 0.5;
        double coneHalfAngleDeg = 40.0;
        double coneHalfAngleCos = Math.cos(Math.toRadians(coneHalfAngleDeg));

        BlockPos center = player.blockPosition();
        int r = (int) Math.ceil(range);

        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-r, -r, -r), center.offset(r, r, r))) {

            double dx = pos.getX() + 0.5 - origin.x;
            double dy = pos.getY() + 0.5 - origin.y;
            double dz = pos.getZ() + 0.5 - origin.z;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > range * range || distSq < 0.01) continue;

            Vec3 toBlock = new Vec3(dx, dy, dz).normalize();
            double dot = toBlock.dot(look); // cosine of angle between full 3D vectors

            if (dot >= coneHalfAngleCos) {
                applyFrostEffect(level, pos.immutable());

                level.sendParticles(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        3, 0.5, 0.5, 0.5, 0.05);
            }
        }

        // Hit entities in the same cone
        AABB searchBox = new AABB(origin.subtract(range, range, range), origin.add(range, range, range));
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, searchBox, e -> e != player)) {
            Vec3 toEntity = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(origin);
            double distSq = toEntity.lengthSqr();
            if (distSq < 0.01 || distSq > range * range) continue;

            double dot = toEntity.normalize().dot(look);
            if (dot >= coneHalfAngleCos) {
                applyFrostEffectToEntity(level, target, power);
            }
        }
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);

        int particleCount = 1 + (int) (progress * 3.0F);

        Vec3 handPosition = SpellUtil.getHandPosition(caster);
        level.sendParticles(ParticleTypes.SNOWFLAKE, handPosition.x, handPosition.y, handPosition.z, particleCount,
                0.15D, 0.25D, 0.15D, 0.01D
        );

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.BREEZE_CHARGE, handPosition, elapsedTicks, progress);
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
        return Component.translatable("spell.doddercraft.flash_freeze_spell").withStyle(getDomain().getColor());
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

        level.setBlockAndUpdate(pos, ModBlocks.SPELL_ICE.get().defaultBlockState());
        SpellIceEventScheduler.trackIce(level, pos);
    }

    private void applyFrostEffectToEntity(ServerLevel level, LivingEntity target, int power) {
        if (!target.canFreeze()) return;

        float damage = 1.0F;
        if (target.isInWaterOrRain()) {
            target.addEffect(new MobEffectInstance(ModEffects.FROZEN, 100, 0, false, true, true));
            damage += 0.5F;
        }

        // Slowness scales gently with power too, capped so it doesn't spiral
        int slowDuration = 40 + (power * 10);
        int slowAmplifier = Math.min(1 + power / 3, 4);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowDuration, slowAmplifier));

        target.hurt(level.damageSources().freeze(), damage);

        // Power scales freeze buildup: higher power pushes the entity further toward "fully frozen"
        int ticksToAdd = 20 + (power * 15); // power 1 -> 35 ticks, power 8 -> 140 ticks (max freeze threshold for most entities)
        int newTicks = Math.min(target.getTicksFrozen() + ticksToAdd, target.getTicksRequiredToFreeze());
        target.setTicksFrozen(newTicks);
    }
}
