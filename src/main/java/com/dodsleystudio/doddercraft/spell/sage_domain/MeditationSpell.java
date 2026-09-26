package com.dodsleystudio.doddercraft.spell.sage_domain;

import com.dodsleystudio.doddercraft.particle.ParticleShapeUtil;
import com.dodsleystudio.doddercraft.spell.core.Spell;
import com.dodsleystudio.doddercraft.spell.core.SpellDomain;
import com.dodsleystudio.doddercraft.spell.sage_domain.unlocks.DomainUnlock;
import com.dodsleystudio.doddercraft.spell.sage_domain.unlocks.DomainUnlocks;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;


public class MeditationSpell implements Spell {
    private static final int COST = 0;
    private static final int COOLDOWN = 400;
    private static final int CASTING_TIME = 200; // 200 for 10 Seconds

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {

            DomainUnlock unlock = DomainUnlocks.findAttemptable(level, serverPlayer);
            if (unlock != null) {
                unlock.unlock(level, serverPlayer);
                return;
            }

            DomainUnlocks.playDefaultSound(level, serverPlayer);
            DomainUnlocks.sendHint(serverPlayer);

            // TODO: BUILD ENLIGHTENMENT MECHANICS
            // player.getData(ModAttachments.SPIRITUAL_DATA).addEnlightenment(2);
        }
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        if (!level.isClientSide() && caster instanceof ServerPlayer serverPlayer) {
            float progress = getCastingProgress(power, remainingUseDuration);
            long seed = serverPlayer.getUUID().getLeastSignificantBits();

            DomainUnlock unlock = DomainUnlocks.findAttemptable(level, serverPlayer);
            if (unlock != null) {
                unlock.onChargeTick(level, serverPlayer);
                chargeUpDomainParticleEffect(level, serverPlayer, unlock.chargeParticle(), progress, seed);
                return;
            }

            chargeUpDomainParticleEffect(level, serverPlayer, ParticleTypes.ENCHANT, progress, seed);
        }
    }

    @Override
    public int getCost(int power) {
        return COST;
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
    public SoundEvent getCastSound() {
        // Overridden to handle playing different sounds on different unlocks (see DomainUnlocks.DEFAULT_SOUND)
        return null;
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.SAGE;
    }

    private void chargeUpDomainParticleEffect(ServerLevel level, ServerPlayer player,
                                              ParticleOptions particle, float progress, long seed) {
        ParticleShapeUtil.gatherInward(
                level, player.getEyePosition(), 5.0D, 2.5D,
                20, particle, progress, seed
        );
    }
}
