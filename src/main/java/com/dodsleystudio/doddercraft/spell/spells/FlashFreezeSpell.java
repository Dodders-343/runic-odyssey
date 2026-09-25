package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.block.events.SpellIceEventScheduler;
import com.dodsleystudio.doddercraft.spell.ModSpellEffects;
import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.data.SpellDomain;
import com.dodsleystudio.doddercraft.spell.util.FrostDomainUtil;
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
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;

        FrostDomainUtil.basicFrostOnCastTick(level, caster, progress, elapsedTicks);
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

        SpellIceEventScheduler.trackIce(level, pos, state); // capture BEFORE overwriting
        level.setBlockAndUpdate(pos, ModBlocks.SPELL_ICE.get().defaultBlockState());
    }

    private void applyFrostEffectToEntity(ServerLevel level, LivingEntity target, int power) {
        if (!target.canFreeze()) return;

        float damage = 1.0F;
        int encasementThreshold = 100;

        if (target.isInWaterOrRain()) {
            target.addEffect(new MobEffectInstance(ModSpellEffects.FROZEN, 100, 0, false, true, true));
            damage += 0.5F;
            encasementThreshold = encasementThreshold / 2;
        }

        // Slowness scales gently with power too, capped, so it doesn't spiral
        int slowDuration = 40 + (power * 10);
        int slowAmplifier = Math.min(1 + power / 3, 4);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowDuration, slowAmplifier));

        target.hurt(level.damageSources().freeze(), damage * power);

        // Power scales freeze buildup: higher power pushes the entity further toward "fully frozen"
        int ticksToAdd = 20 + (power * 15); // power 1 -> 35 ticks, power 8 -> 140 ticks (max freeze threshold for most entities)
        FrostDomainUtil.applyArtificialFreeze(target, ticksToAdd);

        if (target.getTicksFrozen() >= encasementThreshold) {
            FrostDomainUtil.encaseInSpellIce(target);
        }
    }
}
