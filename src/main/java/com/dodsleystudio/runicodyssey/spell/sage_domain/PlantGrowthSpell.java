package com.dodsleystudio.runicodyssey.spell.sage_domain;

import com.dodsleystudio.runicodyssey.particle.ParticleShapeUtil;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.SpellUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class PlantGrowthSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 10; // Half second cooldown
    private static final int CASTING_TIME = 10;
    private static final int RADIUS = 4;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        int radius = getRadius(power);

        spawnReleaseRing(level, player, radius);

        BlockPos center = player.blockPosition();
        RandomSource random = level.getRandom();

        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-radius, -1, -radius),
                center.offset(radius, 1, radius))) {

            BlockState state = level.getBlockState(pos);

            if (state.getBlock() instanceof BonemealableBlock growable
                    && growable.isValidBonemealTarget(level, pos, state)) {

                if (growable.isBonemealSuccess(level, random, pos, state)) {
                    growable.performBonemeal(level, random, pos, state);
                }
                level.levelEvent(2005, pos, 0);
            }
        }
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);

        Vec3 handPosition = SpellUtil.getHandPosition(caster);

        CastVisualUtil.burst(level, handPosition, caster, ParticleTypes.HAPPY_VILLAGER, 3, 0.2D, 0.2D, 0.2D, 0.0D);

        double ringRadius = progress * getRadius(power);
        double rotationOffset = level.getGameTime() * 0.25D;
        ParticleShapeUtil.ringAt(level, handPosition, ringRadius, 24, ParticleTypes.SPORE_BLOSSOM_AIR, rotationOffset);

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.AMETHYST_BLOCK_RESONATE, handPosition, elapsedTicks, progress, 4);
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
                SpellStat.of("area", Unit.AREA, power -> 2 * getRadius(power) + 1));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.SAGE;
    }

    private static int getRadius(int power) {
        return RADIUS + (power-1);
    }

    private void spawnReleaseRing(ServerLevel level, Player player, int radius) {
        Vec3 center = CastVisualUtil.pointOnBody(player, 0.5D);
        ParticleShapeUtil.ringAt(level, center, radius, 32, ParticleTypes.HAPPY_VILLAGER, 0);
    }
}