package com.dodsleystudio.runicodyssey.spell.storm_domain;

import com.dodsleystudio.runicodyssey.particle.ParticleEffectManager;
import com.dodsleystudio.runicodyssey.particle.effect.ParticleStreamEffect;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.SpellUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ControlWeatherSpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 700;
    private static final int CASTING_TIME = 100;
    private static final int DURATION = 600;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        int stormDuration = calculateDuration(power);

        if (level.isThundering() || level.isRaining()) {
            level.setWeatherParameters(0, 0, false, false);
        } else {
            level.setWeatherParameters(0, stormDuration, true, true);

            Vec3 handPosition = SpellUtil.getHandPosition(player);
            Vec3 skyPosition = new Vec3(handPosition.x, level.getMaxBuildHeight(), handPosition.z);

            ParticleEffectManager.register(new ParticleStreamEffect(
                    level,
                    handPosition,
                    skyPosition,
                    ParticleTypes.ELECTRIC_SPARK,
                    ParticleTypes.DOLPHIN,
                    40
            ));
        }
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);

        Vec3 handPosition = CastVisualUtil.handCharge(level, caster, ParticleTypes.ELECTRIC_SPARK, progress);

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.LIGHTNING_BOLT_THUNDER, handPosition, elapsedTicks, progress);
    }

    @Override
    public boolean canCastIn(ServerLevel level) {
        // Nether has a bedrock ceiling and the End has no sky... can't make lightning in a vacuum
        return level.dimension() == Level.OVERWORLD;
    }

    @Override
    public int getCost(int power) {
        return COST;
    }

    @Override
    public int getCooldown(int power) {
        return COOLDOWN * power;
    }

    @Override
    public int getCastingTime(int power) {
        return CASTING_TIME;
    }

    @Override
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("duration", Unit.DURATION, this::calculateDuration));
    }

    @Override
    public List<Component> getNotes(int minPower, int maxPower) {
        return List.of(Component.translatable("spell.runic_odyssey.control_weather_spell.note"));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.STORM;
    }

    private int calculateDuration(int power) {
        return DURATION * power;
    }
}