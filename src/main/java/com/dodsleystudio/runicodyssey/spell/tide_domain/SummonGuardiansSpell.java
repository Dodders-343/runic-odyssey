package com.dodsleystudio.runicodyssey.spell.tide_domain;

import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.summon.SummonUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastMode;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.spell.core.SpellTarget;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEntities;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SummonGuardiansSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 1200;
    private static final int CASTING_TIME = 10;
    private static final double RANGE = 24.0D;

    private static final int BASE_DURATION = 800;
    private static final int DURATION_PER_POWER = 200;
    private static final int POWERS_PER_EXTRA_GUARDIAN = 2;
    private static final float BASE_HEALTH = 30.0F; // A vanilla Guardian
    private static final float HEALTH_PER_POWER = 3.0F;
    private static final float BASE_DAMAGE = 6.0F; // A vanilla Guardian's attack
    private static final float DAMAGE_PER_POWER = 0.9F;
    private static final int ATTACK_TICKS_SAVED_PER_POWER = 6;
    private static final float SCALE_PER_POWER = 0.035F;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        // Ray cast only
    }

    @Override
    public void castAtTarget(ServerLevel level, Player caster, SpellTarget target, int power) {
        if (!(caster instanceof ServerPlayer owner)) return;

        // Halfway between the caster and what they aimed at, facing it. An entity makes them hostile to it, a block
        // leaves them passive.
        Vec3 midpoint = owner.position().add(target.location()).scale(0.5D);
        LivingEntity hostileTarget = target.entity();

        SummonUtil.summon(level, owner, ModSpellEntities.SUMMONED_GUARDIAN.get(), getCount(power),
                midpoint, target.location(), getDuration(power), hostileTarget, ParticleTypes.BUBBLE_POP,
                guardian -> guardian.configure(getHealth(power), getDamage(power), getAttackTicks(power), getScale(power)));
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;

        Vec3 handPosition = CastVisualUtil.handCharge(level, caster, ParticleTypes.DOLPHIN, progress);
        SoundShapeUtil.risingOverTime(level, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, handPosition, elapsedTicks, progress, 10);
    }

    @Override
    public SpellCastMode getPrimaryCastMode() {
        return SpellCastMode.TARGET_RAY;
    }

    @Override
    public double getTargetingRange(int power) {
        return RANGE;
    }

    @Override
    public int getCost(int power) { return COST * power; }

    @Override
    public int getCooldown(int power) { return COOLDOWN; }

    @Override
    public int getCastingTime(int power) {
        return CASTING_TIME + (5 * power);
    }

    @Override
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("guardians", Unit.NONE, SummonGuardiansSpell::getCount),
                SpellStat.of("health", Unit.NONE, SummonGuardiansSpell::getHealth),
                SpellStat.of("damage", Unit.NONE, SummonGuardiansSpell::getDamage),
                SpellStat.of("duration", Unit.DURATION, SummonGuardiansSpell::getDuration));
    }

    @Override
    public List<Component> getNotes(int minPower, int maxPower) {
        return List.of(Component.translatable("spell.runic_odyssey.summon_guardians_spell.note"));
    }

    @Override
    public SpellDomain getDomain() { return SpellDomain.TIDE; }

    static int getCount(int power) {
        return 1 + (power + POWERS_PER_EXTRA_GUARDIAN - 1) / POWERS_PER_EXTRA_GUARDIAN;
    }

    static int getDuration(int power) {
        return BASE_DURATION + DURATION_PER_POWER * power;
    }

    static float getHealth(int power) {
        return BASE_HEALTH + HEALTH_PER_POWER * (power - 1);
    }

    static float getDamage(int power) {
        return BASE_DAMAGE + DAMAGE_PER_POWER * (power - 1);
    }

    static int getAttackTicks(int power) {
        return Math.max(1, SummonedGuardian.VANILLA_ATTACK_TICKS - ATTACK_TICKS_SAVED_PER_POWER * (power - 1));
    }

    static float getScale(int power) {
        return 1.0F + SCALE_PER_POWER * (power - 1);
    }
}
