package com.dodsleystudio.runicodyssey.spell.sculk_domain;

import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.SpellUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class SonicBoomSpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 68;
    private static final int CASTING_TIME = 34; // The Warden's wind-up sound effect is 34

    private static final double BASE_RANGE = 8.0D;
    private static final double RANGE_PER_POWER = 2.0D;
    private static final double BEAM_RADIUS = 0.4D;

    private static final float BASE_DAMAGE = 4.0F;
    private static final float DAMAGE_PER_POWER = 2.0F;
    private static final double KNOCKBACK_HORIZONTAL = 2.5D;
    private static final double KNOCKBACK_VERTICAL = 0.5D;

    @Override
    public void cast(ServerLevel level, Player caster, int power) {
        Vec3 origin = SpellUtil.getHandPosition(caster);
        Vec3 direction = caster.getLookAngle();
        double range = getRange(power);
        Vec3 end = origin.add(direction.scale(range));

        for (int i = 1; i <= Mth.floor(range); i++) {
            Vec3 pos = origin.add(direction.scale(i));
            level.sendParticles(ParticleTypes.SONIC_BOOM, pos.x, pos.y, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }

        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 3.0F, 1.0F);

        AABB searchBox = new AABB(origin, end).inflate(BEAM_RADIUS + 1.25D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, searchBox,
                e -> e != caster && e.isAlive() && !e.isSpectator())) {
            AABB hitBox = target.getBoundingBox().inflate(BEAM_RADIUS);
            if (!hitBox.contains(origin) && hitBox.clip(origin, end).isEmpty()) continue;

            hit(level, caster, target, direction, power);
        }
    }

    private void hit(ServerLevel level, Player caster, LivingEntity target, Vec3 direction, int power) {
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 3.0F, 1.0F);

        target.hurt(level.damageSources().sonicBoom(caster), getDamage(power));

        double resistance = 1.0D - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        target.push(direction.x * KNOCKBACK_HORIZONTAL * resistance,
                direction.y * KNOCKBACK_VERTICAL * resistance,
                direction.z * KNOCKBACK_HORIZONTAL * resistance);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);
        Vec3 handPosition = CastVisualUtil.handCharge(level, caster, ParticleTypes.SCULK_SOUL, progress);

        if (caster.getTicksUsingItem() == 0) {
            level.playSound(null, handPosition.x, handPosition.y, handPosition.z,
                    SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 3.0F, 1.0F);
        }
    }

    @Override
    public SoundEvent getCastSound() {
        // Don't play a sound because it is handled separately in the cast itself.
        return null;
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
                SpellStat.of("length", Unit.BLOCKS, SonicBoomSpell::getRange),
                SpellStat.of("damage", Unit.NONE, SonicBoomSpell::getDamage));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.SCULK;
    }

    private static float getDamage(int power) {
        return BASE_DAMAGE + DAMAGE_PER_POWER * power;
    }

    private static double getRange(int power) {
        return BASE_RANGE + RANGE_PER_POWER * power;
    }
}
