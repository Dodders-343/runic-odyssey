package com.dodsleystudio.runicodyssey.spell.flame_domain;

import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.ConeAoeUtil;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.spell.frost_domain.FrostDomainUtil;
import com.dodsleystudio.runicodyssey.spell.frost_domain.SpellIceTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class FlashIgniteSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 10; // Half second cooldown
    private static final int CASTING_TIME = 10;

    private static final double CONE_HALF_ANGLE_DEGREES = 40.0;
    private static final float GROUND_FIRE_CHANCE = 0.1F;
    private static final float AIR_FLAME_CHANCE = 0.7F;
    private static final int BASE_BURN_SECONDS = 3;
    private static final int THAW_BASE = 100;
    private static final int THAW_PER_POWER = 50;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        Vec3 origin = CastVisualUtil.pointOnBody(player, 0.5D);
        Vec3 look = player.getLookAngle();

        double range = getRange(power);
        RandomSource random = level.getRandom();

        for (BlockPos pos : ConeAoeUtil.positionsInCone(origin, look, range, CONE_HALF_ANGLE_DEGREES)) {
            BlockState state = LoadedChunkUtil.getBlockState(level, pos);
            if (state == null) continue;

            if (state.is(ModBlocks.SPELL_ICE)) {
                SpellIceTracker.addThaw(level, pos, THAW_BASE + THAW_PER_POWER * power);
            }

            boolean ignited = ignitePosition(level, player, pos, state, random);
            if (ignited) {
                level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        3, 0.3, 0.3, 0.3, 0.02);
            } else if (state.isAir() && random.nextFloat() < AIR_FLAME_CHANCE) {
                level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        2, 0.4, 0.4, 0.4, 0.03);
                level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        1, 0.4, 0.4, 0.4, 0.03);
            }
        }

        for (LivingEntity target : ConeAoeUtil.livingEntitiesInCone(level, origin, look, range, CONE_HALF_ANGLE_DEGREES, e -> e != player)) {
            applyIgniteEffectToEntity(player, target, power);
        }
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;

        FlameDomainUtil.basicFlameOnCastTick(level, caster, progress, elapsedTicks);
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
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("cone", Unit.BLOCKS, FlashIgniteSpell::getRange),
                SpellStat.of("damage", Unit.NONE, FlashIgniteSpell::getDamage),
                SpellStat.of("burn", Unit.DURATION, power -> getBurnSeconds(power) * 20));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.FLAME;
    }

    private static double getRange(int power) {
        return 6.0 + power * 0.5;
    }

    private static float getDamage(int power) {
        return power;
    }

    private static int getBurnSeconds(int power) {
        return BASE_BURN_SECONDS + power;
    }

    private boolean ignitePosition(ServerLevel level, Player player, BlockPos pos, BlockState state, RandomSource random) {
        if (!state.isAir()) {
            return FlameDomainUtil.igniteBlock(level, player, pos);
        }

        // Flammable surroundings always catch; open ground only takes flame in a sweeping scatter
        if (!FlameDomainUtil.isNextToFlammable(level, pos) && random.nextFloat() >= GROUND_FIRE_CHANCE) {
            return false;
        }
        return FlameDomainUtil.igniteBlock(level, player, pos);
    }

    private void applyIgniteEffectToEntity(Player caster, LivingEntity target, int power) {
        FrostDomainUtil.thawEntity(target);
        FlameDomainUtil.igniteEntity(target, caster, getBurnSeconds(power));
        target.hurt(FlameDomainUtil.fireDamageSource(target, caster), getDamage(power));
    }
}
