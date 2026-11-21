package com.dodsleystudio.runicodyssey.spell.flame_domain;

import com.dodsleystudio.runicodyssey.spell.common.SpellUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class FireballSpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 60;
    private static final int CASTING_TIME = 20;
    private static final float BASE_POWER = 4.0F;
    private static final double LAUNCH_SPEED = 2;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        int explosionPower = getExplosionPower(power);

        Vec3 look = player.getLookAngle();
        Vec3 launchVelocity = look.scale(LAUNCH_SPEED);

        Vec3 handPosition = SpellUtil.getHandPosition(player);

        LargeFireball fireball = new LargeFireball(level, player, launchVelocity, explosionPower);
        fireball.setPos(handPosition.x + look.x, handPosition.y, handPosition.z + look.z);

        level.addFreshEntity(fireball);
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
        return COOLDOWN + (10 * (power-1));
    }

    @Override
    public int getCastingTime(int power) {
        int added = (CASTING_TIME / 2) * power;
        return CASTING_TIME + added;
    }

    @Override
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("strength", Unit.NONE, FireballSpell::getExplosionPower));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.FLAME;
    }

    private static int getExplosionPower(int power) {
        return Math.round(BASE_POWER + (power - 1));
    }
}
