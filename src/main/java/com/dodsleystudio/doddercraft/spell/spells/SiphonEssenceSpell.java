package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.spell.ModAttachments;
import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.SpellCastModeEnum;
import com.dodsleystudio.doddercraft.spell.SpellDomain;
import com.dodsleystudio.doddercraft.spell.data.EssenceData;
import com.dodsleystudio.doddercraft.spell.util.ExperienceCalcUtil;
import com.dodsleystudio.doddercraft.spell.util.SpellUtil;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class SiphonEssenceSpell implements Spell {
    private static final int COST = 0;
    private static final int COOLDOWN = 20; // Half second cooldown
    private static final int CASTING_TIME = 30;
    private static final double RANGE = 16.0D;


    @Override
    public void cast(ServerLevel level, Player player, int power) {
        // Entity cast only
    }

    @Override
    public void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        int levelBeforeDrain = 0;
        if (target instanceof Player player) {
            levelBeforeDrain = player.experienceLevel;
        }

        int drained = drainExperience(target, power);

        if (drained > 0) {
            float damage = drained * 2.0f;
            target.hurt(level.damageSources().magic(), damage);

            if (target instanceof Player) {
                int levelAfterDrain = levelBeforeDrain - Math.min(levelBeforeDrain, power);
                int expDrained = ExperienceCalcUtil.getExperienceBetweenLevels(levelAfterDrain, levelBeforeDrain);

                int actualGained = Math.max(1, expDrained / 2);
                grantExperiencePoints(caster, actualGained);
            } else {
                int expDrained = ExperienceCalcUtil.getExperienceForLevel(drained);
                int actualGained = Math.max(1, expDrained / 2);
                grantExperiencePoints(caster, actualGained);
            }

        } else {
            target.hurt(level.damageSources().magic(), power * 2.0f);
        }

        // Build corruption as a Sculk spell
        caster.getData(ModAttachments.SPIRITUAL_DATA).addCorruption(power);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        if (target == null || !target.isAlive()) { return; }
        spawnEssenceStream(level, caster, target);
    }

    @Override
    public SpellCastModeEnum getPrimaryCastMode() {
        return SpellCastModeEnum.TARGET_ENTITY;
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
    public Component getDisplayName() {
        return Component.literal("Siphon Essence").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.SCULK;
    }

    private int drainExperience(LivingEntity target, int amount) {
        // Players -> drain XP levels directly
        if (target instanceof Player player) {
            int drained = Math.min(player.experienceLevel, amount);

            if (drained <= 0) { return 0; }

            player.giveExperienceLevels(-drained);

            return drained;
        }

        // NPCs -> drain essence
        EssenceData data = target.getData(ModAttachments.ESSENCE_DATA);
        return data.removeEssence(amount);
    }

    private void grantExperiencePoints(Player player, int amount) {
        if (amount > 0) {
            player.giveExperiencePoints(amount);
            player.level().playSound(null, player.blockPosition(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 0.45F + (player.getRandom().nextFloat() * 0.1F));
        }
    }

    private void spawnEssenceStream(ServerLevel level, Player caster, LivingEntity target) {
        if (target == null) {
            return;
        }

        // Soul tether starts at chest height.
        Vec3 start = target.position().add(0.0D, target.getBbHeight() * 0.65, 0.0D);

        // End at caster's hand position
        Vec3 end = SpellUtil.getHandPosition(caster);

        Vec3 direction = end.subtract(start);
        double distance = direction.length();

        if (distance <= 0.1D) {
            return;
        }

        direction = direction.normalize();

        // Main stream
        for (double d = 0; d < distance; d += 0.3D) {
            Vec3 position = start.add(direction.scale(d));

            // Slight random movement
            position = position.add(
                    (level.random.nextDouble() - 0.5D) * 0.12D,
                    (level.random.nextDouble() - 0.5D) * 0.12D,
                    (level.random.nextDouble() - 0.5D) * 0.12D
            );

            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, position.x, position.y, position.z, 1,
                    0, 0, 0, 0);
        }

        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.WITHER_AMBIENT, SoundSource.PLAYERS, 0.25F, 0.7F + (caster.getRandom().nextFloat() * 0.1F));

        // Essence leaking from the target
        level.sendParticles(ParticleTypes.SCULK_SOUL, start.x, start.y, start.z, 4,
                0.25D, 0.4D, 0.25D, 0.01D);

        // Essence travelling down the tether
        if (level.random.nextFloat() < 0.35F) {
            Vec3 soulPos = start.add(direction.scale(distance * level.random.nextDouble()));

            level.sendParticles(ParticleTypes.SCULK_SOUL, soulPos.x, soulPos.y, soulPos.z, 1,
                    0.02D, 0.02D, 0.02D, 0.0D);
        }

        // Essence being absorbed by the caster
        level.sendParticles(ParticleTypes.SCULK_SOUL, end.x, end.y, end.z, 1,
                0.15D, 0.25D, 0.15D, 0.01D
        );
    }
}
