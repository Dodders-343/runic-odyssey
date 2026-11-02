package com.dodsleystudio.runicodyssey.spell.sage_domain.unlocks;

import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.sage_domain.DomainKnowledge;
import com.dodsleystudio.runicodyssey.util.PlayerUtil;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;

public class TideUnlock implements DomainUnlock {

    @Override
    public SpellDomain domain() {
        return SpellDomain.TIDE;
    }

    @Override
    public boolean isAttemptable(ServerLevel level, ServerPlayer player) {
        if (!player.isUnderWater()) {
            return false; // Player not underwater, don't check for Ocean Monument
        }

        // Player must be within an Ocean Monument
        return PlayerUtil.isInsideStructure(level, player, BuiltinStructures.OCEAN_MONUMENT);
    }

    @Override
    public ParticleOptions chargeParticle() {
        return ParticleTypes.DOLPHIN;
    }

    @Override
    public void unlock(ServerLevel level, ServerPlayer player) {
        DomainKnowledge.grant(level, player, domain(), ParticleTypes.BUBBLE_POP, domain().getCastSound());
    }
}
