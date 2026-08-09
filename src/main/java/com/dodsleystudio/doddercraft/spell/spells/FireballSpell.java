package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.SpellDomain;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.phys.Vec3;

public class FireballSpell implements Spell {
    private static final int COST = 10;
    private static final int COOLDOWN = 60;
    private static final int CASTING_TIME = 20;
    private static final float BASE_POWER = 4.0F;
    private static final double LAUNCH_SPEED = 2;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        int explosionPower = Math.round(BASE_POWER + (power - 1));

        Vec3 look = player.getLookAngle();
        Vec3 launchVelocity = look.scale(LAUNCH_SPEED);

        LargeFireball fireball = new LargeFireball(level, player, launchVelocity, explosionPower);
        fireball.setPos(player.getX() + look.x, player.getEyeY(), player.getZ() + look.z);

        level.addFreshEntity(fireball);
    }

    @Override
    public int getCost(int power) {
        // Fireball is a powerful spell, its cost should be HIGH.
        return COST * power * power;
    }

    @Override
    public int getCooldown(int power) {
        return COOLDOWN * power;
    }

    @Override
    public int getCastingTime(int power) {
        int added = (CASTING_TIME / 2) * power;
        return CASTING_TIME + added;
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Fireball").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.FLAME;
    }
}