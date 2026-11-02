package com.dodsleystudio.runicodyssey.spell.sage_domain.unlocks;

import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.sage_domain.DomainKnowledge;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class SageUnlock implements DomainUnlock {

    @Override
    public SpellDomain domain() {
        return SpellDomain.SAGE;
    }

    @Override
    public boolean isAttemptable(ServerLevel level, ServerPlayer player) {
        return level.dimension() == Level.OVERWORLD;
    }

    @Override
    public ParticleOptions chargeParticle() {
        return ParticleTypes.GLOW;
    }

    @Override
    public void unlock(ServerLevel level, ServerPlayer player) {
        DomainKnowledge.grant(level, player, domain(), ParticleTypes.HAPPY_VILLAGER, DomainUnlocks.DEFAULT_SOUND);
    }
}
