package com.dodsleystudio.runicodyssey.spell.void_domain;

import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.SpellUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.spell.void_domain.DragonsBreathProjectile;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class DragonsBreathSpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 800;
    private static final int CASTING_TIME = 20;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        Vec3 look = player.getLookAngle();
        Vec3 handPosition = SpellUtil.getHandPosition(player);

        DragonsBreathProjectile dragonsBreath = new DragonsBreathProjectile(level, player, look, power);
        dragonsBreath.setPos(handPosition.x, handPosition.y, handPosition.z);

        level.addFreshEntity(dragonsBreath);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);
        Vec3 handPosition = CastVisualUtil.handCharge(level, caster, ParticleTypes.DRAGON_BREATH, progress);

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.ENDER_DRAGON_SHOOT, handPosition, elapsedTicks, progress);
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
        return CASTING_TIME + ((CASTING_TIME / 2) * (power - 1));
    }

    @Override
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("radius", Unit.BLOCKS, DragonsBreathProjectile::getMaxRadius),
                SpellStat.effect(MobEffects.HARM, DragonsBreathProjectile::getHarmAmplifier),
                SpellStat.fixed("duration", Unit.DURATION, DragonsBreathProjectile.CLOUD_DURATION));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.VOID;
    }
}