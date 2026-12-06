package com.dodsleystudio.runicodyssey.spell.sculk_domain;

import com.dodsleystudio.runicodyssey.particle.ParticleShapeUtil;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.ExperienceCalcUtil;
import com.dodsleystudio.runicodyssey.spell.common.SpellUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastMode;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellAttachments;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SiphonEssenceSpell implements Spell {
    private static final int COST = 0;
    private static final int COOLDOWN = 20;
    private static final int CASTING_TIME = 30;
    private static final double RANGE = 16.0D;


    @Override
    public void cast(ServerLevel level, Player player, int power) {
        // Entity cast only
    }

    @Override
    public void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        int drained = drainExperience(target, power);
        DamageSource indirectMagicFromCaster = level.damageSources().indirectMagic(caster, caster);

        if (drained > 0) {
            float damage = drained * 2.0f;
            target.hurt(indirectMagicFromCaster, damage);

            int expDrained = ExperienceCalcUtil.getExperienceForLevel(drained);
            int actualGained = Math.max(1, expDrained / 2);
            grantExperiencePoints(caster, actualGained);

        } else {
            target.hurt(indirectMagicFromCaster, power * 3.0f);
        }

        // TODO: BUILD CORRUPTION MECHANICS
        caster.getData(ModSpellAttachments.SPIRITUAL_DATA).addCorruption(power);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        if (target == null || !target.isAlive()) { return; }

        float progress = getCastingProgress(power, remainingUseDuration);
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;

        SoundShapeUtil.risingOverTime(level, SoundEvents.WITHER_AMBIENT, caster.position(), elapsedTicks, progress, 5);

        // Soul tether starts at chest height, End at caster's hand position
        Vec3 start = CastVisualUtil.pointOnBody(target, 0.65D);
        Vec3 end = SpellUtil.getHandPosition(caster);
        ParticleShapeUtil.spawnParticleStream(level, start, end, ParticleTypes.OMINOUS_SPAWNING, ParticleTypes.SCULK_SOUL);

        // Essence leaking from the target
        CastVisualUtil.burst(level, start, target, ParticleTypes.SCULK_SOUL, 4, 0.25D, 0.4D, 0.25D, 0.01D);

        // Essence being absorbed by the caster
        CastVisualUtil.burst(level, end, caster, ParticleTypes.SCULK_SOUL, 1, 0.15D, 0.25D, 0.15D, 0.01D);
    }

    @Override
    public SpellCastMode getPrimaryCastMode() {
        return SpellCastMode.TARGET_ENTITY;
    }

    @Override
    public int getCost(int power) {
        return COST;
    }

    @Override
    public int getCooldown(int power) {
        return COOLDOWN + (20 * (power-1));
    }

    @Override
    public int getCastingTime(int power) {
        return CASTING_TIME + (10 * (power-1));
    }

    @Override
    public double getTargetingRange(int power) {
        return RANGE;
    }

    @Override
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("levels", Unit.NONE, power -> power));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.SCULK;
    }

    private int drainExperience(LivingEntity target, int amount) {
        // Players -> drain the points of that many levels counted from zero, the same as essence, so a high-level
        // player loses no more than a low-level one. Only whole levels they can cover are taken.
        if (target instanceof Player player) {
            int affordable = (int) ExperienceCalcUtil.getLevelsForExperience(ExperienceCalcUtil.getTotalExperience(player));
            int drained = Math.min(affordable, amount);

            if (drained <= 0) { return 0; }

            ExperienceCalcUtil.spendExperience(player, ExperienceCalcUtil.getExperienceForLevel(drained));

            return drained;
        }

        // NPCs -> drain essence
        EssenceData data = target.getData(ModSpellAttachments.ESSENCE_DATA);
        return data.removeEssence(amount);
    }

    // Mending items are repaired first, as with XP orbs, and only the rest reaches the XP bar
    private void grantExperiencePoints(Player player, int amount) {
        if (amount > 0) {
            int left = player instanceof ServerPlayer serverPlayer
                    ? ExperienceCalcUtil.repairWithExperience(serverPlayer, amount)
                    : amount;
            player.giveExperiencePoints(left);
            player.level().playSound(null, player.blockPosition(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 0.45F + (player.getRandom().nextFloat() * 0.1F));
        }
    }
}
