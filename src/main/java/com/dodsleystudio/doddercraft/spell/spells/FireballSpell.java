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
    public int getCost() {
        return COST;
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Fireball");
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.FLAME;
    }
}