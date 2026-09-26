package com.dodsleystudio.doddercraft.spell.sage_domain;

import com.dodsleystudio.doddercraft.advancements.ModCriteriaTriggers;
import com.dodsleystudio.doddercraft.particle.ParticleEffectManager;
import com.dodsleystudio.doddercraft.particle.effect.HelixEffect;
import com.dodsleystudio.doddercraft.spell.core.SpellDomain;
import com.dodsleystudio.doddercraft.spell.registry.ModSpellAttachments;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/**
 * Grants a spell domain to a player. Only Meditation grants domains for now.
 */
public final class DomainKnowledge {

    private DomainKnowledge() {}

    public static void grant(ServerLevel level, ServerPlayer player, SpellDomain domain,
                             ParticleOptions unlockParticle, SoundEvent sound) {
        // Mechanical
        ModSpellAttachments.addKnownDomain(player, domain);
        ModCriteriaTriggers.domainKnowledgeGained(domain).trigger(player);

        // Visual
        unlockParticleEffect(level, player, unlockParticle);
        player.displayClientMessage(
                Component.translatable("message.doddercraft.unlock_" + domain.getId() + "_domain.success").withStyle(domain.getColor()),
                true
        );

        // Audio
        float pitch = SoundShapeUtil.randomPitch(level);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 0.75F, pitch);
    }

    private static void unlockParticleEffect(ServerLevel level, ServerPlayer player, ParticleOptions particle) {
        ParticleEffectManager.register(new HelixEffect(
                level,
                player.position(),
                0.75D,
                2.0,
                3,
                10,
                3.0D,
                particle,
                0.25D,
                20
        ));
    }
}
