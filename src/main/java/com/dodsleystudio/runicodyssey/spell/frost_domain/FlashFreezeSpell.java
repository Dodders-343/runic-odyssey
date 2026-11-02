package com.dodsleystudio.runicodyssey.spell.frost_domain;

import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.ConeAoeUtil;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

public class FlashFreezeSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 10; // Half second cooldown
    private static final int CASTING_TIME = 10;
    private static final double CONE_HALF_ANGLE_DEGREES = 40.0;


    @Override
    public void cast(ServerLevel level, Player player, int power) {
        Vec3 origin = CastVisualUtil.pointOnBody(player, 0.5D);
        Vec3 look = player.getLookAngle();

        double range = 6.0 + power * 0.5;

        for (BlockPos pos : ConeAoeUtil.positionsInCone(origin, look, range, CONE_HALF_ANGLE_DEGREES)) {
            applyFrostEffect(level, pos);

            level.sendParticles(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    3, 0.5, 0.5, 0.5, 0.05);
        }

        for (LivingEntity target : ConeAoeUtil.livingEntitiesInCone(level, origin, look, range, CONE_HALF_ANGLE_DEGREES, e -> e != player)) {
            applyFrostEffectToEntity(level, player, target, power);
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
    public SpellDomain getDomain() {
        return SpellDomain.FROST;
    }

    private void applyFrostEffect(ServerLevel level, BlockPos pos) {
        BlockState state = LoadedChunkUtil.getBlockState(level, pos);
        if (state == null || !(state.getBlock() == Blocks.WATER || state.getFluidState().is(Fluids.WATER))) {
            return;
        }

        SpellIceTracker.trackIce(level, pos, state); // capture BEFORE overwriting
        level.setBlockAndUpdate(pos, ModBlocks.SPELL_ICE.get().defaultBlockState());
    }

    private void applyFrostEffectToEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        if (!target.canFreeze()) return;

        float damage = 1.0F;
        int encasementThreshold = 100;

        if (target.isInWaterOrRain()) {
            target.addEffect(new MobEffectInstance(ModSpellEffects.FROZEN, 100, 0, false, true, true));
            FrozenTracker.setOwner(target, caster.getUUID());
            damage += 0.5F;
            encasementThreshold = encasementThreshold / 2;
        }

        // Slowness scales gently with power too, capped, so it doesn't spiral
        int slowDuration = 40 + (power * 10);
        int slowAmplifier = Math.min(1 + power / 3, 4);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowDuration, slowAmplifier));

        target.hurt(FrostDomainUtil.freezeDamageSource(target, caster), damage * power);

        // Power scales freeze buildup: higher power pushes the entity further toward "fully frozen"
        int ticksToAdd = 20 + (power * 15); // power 1 -> 35 ticks, power 8 -> 140 ticks (max freeze threshold for most entities)
        FrostDomainUtil.applyArtificialFreeze(target, ticksToAdd);

        if (target.getTicksFrozen() >= encasementThreshold) {
            FrostDomainUtil.encaseInSpellIce(target, caster);
        }
    }
}
