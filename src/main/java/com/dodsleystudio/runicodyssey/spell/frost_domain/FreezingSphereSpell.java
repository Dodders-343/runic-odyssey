package com.dodsleystudio.runicodyssey.spell.frost_domain;

import com.dodsleystudio.runicodyssey.spell.common.SpellUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class FreezingSphereSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 100;
    private static final int CASTING_TIME = 10;

    private static final double BASE_RADIUS = 3.0;
    private static final int BASE_FREEZE_INCREMENT = 2;
    private static final int BASE_DURATION = 80;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        double radius = getRadius(power);
        int freezeIncrement = BASE_FREEZE_INCREMENT + power;
        int sphereDuration = getSphereDuration(power);

        Vec3 look = player.getLookAngle();
        FreezingSphereProjectile projectile = new FreezingSphereProjectile(
                level, player, look, radius, freezeIncrement, sphereDuration
        );

        Vec3 handPosition = SpellUtil.getHandPosition(player);
        projectile.setPos(handPosition.x, handPosition.y, handPosition.z);

        level.addFreshEntity(projectile);

        level.playSound(null, handPosition.x, handPosition.y, handPosition.z,
                SoundEvents.BREEZE_SHOOT, SoundSource.PLAYERS, 0.6F, 1.2F);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);
        int elapsedTicks = getCastingTime(power) - remainingUseDuration;

        FrostDomainUtil.basicFrostOnCastTick(level, caster, progress, elapsedTicks);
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
                SpellStat.of("radius", Unit.BLOCKS, FreezingSphereSpell::getRadius),
                SpellStat.of("duration", Unit.DURATION, FreezingSphereSpell::getSphereDuration));
    }

    @Override
    public SpellDomain getDomain() { return SpellDomain.FROST; }

    private static double getRadius(int power) {
        return BASE_RADIUS + (power * 0.4);
    }

    private static int getSphereDuration(int power) {
        return BASE_DURATION + (power * 20);
    }
}
