package com.dodsleystudio.runicodyssey.spell.sage_domain;

import com.dodsleystudio.runicodyssey.particle.ParticleEffectManager;
import com.dodsleystudio.runicodyssey.particle.ParticleShapeUtil;
import com.dodsleystudio.runicodyssey.particle.effect.HelixEffect;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.SpellUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastMode;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastState;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellTarget;
import com.dodsleystudio.runicodyssey.spell.sage_domain.plant_growth.PlantGrowthTracker;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class PlantGrowthSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 60;
    private static final int CASTING_TIME = 20;
    private static final double RANGE = 20.0D;

    private static final double BASE_RADIUS = 2.5D;
    private static final double RADIUS_PER_POWER = 0.5D;
    private static final int BASE_DURATION = 100;
    private static final int DURATION_PER_POWER = 30;
    private static final int PULSE_INTERVAL = 20;

    private static final int PREVIEW_INTERVAL_TICKS = 2;
    private static final float PREVIEW_BASE_PARTICLES = 2.0F;
    private static final float PREVIEW_PARTICLES_AT_FULL_CHARGE = 8.0F;

    // Shift-cast: the sphere is centred on the caster
    @Override
    public void cast(ServerLevel level, Player player, int power) {
        startSphere(level, player, player.position(), power);
    }

    // Ray cast: the sphere is centred on the block the caster is looking at
    @Override
    public void castAtTarget(ServerLevel level, Player caster, SpellTarget target, int power) {
        startSphere(level, caster, target.location(), power);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);

        Vec3 handPosition = SpellUtil.getHandPosition(caster);

        CastVisualUtil.burst(level, handPosition, caster, ParticleTypes.HAPPY_VILLAGER, 3, 0.2D, 0.2D, 0.2D, 0.0D);

        // Shows where the sphere will grow: at the targeted point, or around the caster when shift-casting
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        if (elapsedTicks % PREVIEW_INTERVAL_TICKS == 0) {
            SpellTarget point = SpellCastState.getPoint(caster);
            Vec3 center = point != null ? point.location() : caster.position();
            int particles = Math.round(PREVIEW_BASE_PARTICLES + progress * PREVIEW_PARTICLES_AT_FULL_CHARGE);

            ParticleShapeUtil.ambientSphereAt(level, center, getRadius(power), particles, ParticleTypes.SPORE_BLOSSOM_AIR);
            ParticleShapeUtil.ambientSphereAt(level, center, getRadius(power), particles / 2, ParticleTypes.HAPPY_VILLAGER);
        }

        SoundShapeUtil.risingOverTime(level, SoundEvents.AMETHYST_BLOCK_RESONATE, handPosition, elapsedTicks, progress, 4);
    }

    @Override
    public SpellCastMode getPrimaryCastMode() {
        return SpellCastMode.TARGET_RAY;
    }

    @Override
    public SpellCastMode getShiftCastMode() {
        return SpellCastMode.SELF;
    }

    @Override
    public boolean rayHitsEntities() {
        return false;
    }

    @Override
    public double getTargetingRange(int power) {
        return RANGE;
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
                SpellStat.of("radius", Unit.BLOCKS, PlantGrowthSpell::getRadius),
                SpellStat.of("duration", Unit.DURATION, PlantGrowthSpell::getDuration),
                SpellStat.fixed("reach", Unit.BLOCKS, RANGE));
    }

    @Override
    public List<Component> getNotes(int minPower, int maxPower) {
        return List.of(Component.translatable("spell.runic_odyssey.plant_growth_spell.note"));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.SAGE;
    }

    private static double getRadius(int power) {
        return BASE_RADIUS + (power * RADIUS_PER_POWER);
    }

    private static int getDuration(int power) {
        return BASE_DURATION + (power * DURATION_PER_POWER);
    }

    private void startSphere(ServerLevel level, Player caster, Vec3 origin, int power) {
        double radius = getRadius(power);

        PlantGrowthTracker.spawnSphere(level, origin, radius, getDuration(power), PULSE_INTERVAL, caster.getUUID());

        ParticleShapeUtil.ringAt(level, origin, radius, 32, ParticleTypes.HAPPY_VILLAGER, 0);
        ParticleEffectManager.register(new HelixEffect(
                level, origin, radius, radius, 3, 12,
                2.0, ParticleTypes.HAPPY_VILLAGER, 0.3, 20
        ));
    }
}
