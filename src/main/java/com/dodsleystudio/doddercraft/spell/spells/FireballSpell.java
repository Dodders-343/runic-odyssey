package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.data.SpellDomain;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import com.dodsleystudio.doddercraft.spell.util.SpellUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.phys.Vec3;

public class FireballSpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 60;
    private static final int CASTING_TIME = 20;
    private static final float BASE_POWER = 4.0F;
    private static final double LAUNCH_SPEED = 2;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        int explosionPower = Math.round(BASE_POWER + (power - 1));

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

        ParticleOptions particleType = progress >= 0.75F ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME;
        int particleCount = 1 + (int) (progress * 3.0F);

        Vec3 handPosition = SpellUtil.getHandPosition(caster);
        level.sendParticles(particleType, handPosition.x, handPosition.y, handPosition.z, particleCount,
                0.15D, 0.25D, 0.15D, 0.01D
        );

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.BLAZE_BURN, handPosition, elapsedTicks, progress);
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
    public Component getDisplayName() {
        return Component.translatable("spell.doddercraft.fireball_spell").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.FLAME;
    }
}