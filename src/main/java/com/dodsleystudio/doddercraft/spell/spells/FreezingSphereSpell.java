package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.data.SpellDomain;
import com.dodsleystudio.doddercraft.spell.entities.FreezingSphereProjectile;
import com.dodsleystudio.doddercraft.spell.util.FrostDomainUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class FreezingSphereSpell implements Spell {
    private static final int COST = 1;
    private static final int COOLDOWN = 100;
    private static final int CASTING_TIME = 10;

    private static final double BASE_RADIUS = 3.0;
    private static final int BASE_FREEZE_INCREMENT = 2;
    private static final int BASE_DURATION = 80;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        double radius = BASE_RADIUS + (power * 0.4);
        int freezeIncrement = BASE_FREEZE_INCREMENT + power;
        int sphereDuration = BASE_DURATION + (power * 20);

        FreezingSphereProjectile projectile = new FreezingSphereProjectile(
                level, player, radius, freezeIncrement, sphereDuration
        );

        Vec3 look = player.getLookAngle();
        projectile.shoot(look.x, look.y, look.z, 1.5F, 1.0F);

        level.addFreshEntity(projectile);

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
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
    public Component getDisplayName() {
        return Component.translatable("spell.doddercraft.freezing_sphere_spell").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() { return SpellDomain.FROST; }
}
