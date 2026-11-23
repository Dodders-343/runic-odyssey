package com.dodsleystudio.runicodyssey.spell.sage_domain.unlocks;

import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.sage_domain.DomainKnowledge;
import com.dodsleystudio.runicodyssey.util.PlayerUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;

public class VoidUnlock implements DomainUnlock {

    @Override
    public SpellDomain domain() {
        return SpellDomain.VOID;
    }

    @Override
    public boolean isAttemptable(ServerLevel level, ServerPlayer player) {
        // Anywhere in the End itself, or the stronghold that leads there
        if (level.dimension() == Level.END) {
            return true;
        }

        if (level.dimension() != Level.OVERWORLD) {
            return false;
        }

        BlockPos pos = player.blockPosition();
        boolean isInStrongholdYRange = pos.getY() <= 20 && pos.getY() >= -40;
        if (!isInStrongholdYRange) {
            return false;
        }

        if (level.canSeeSky(pos)) {
            return false;
        }

        // Player must be within an End Stronghold
        return PlayerUtil.isInsideStructure(level, player, BuiltinStructures.STRONGHOLD);
    }

    @Override
    public ParticleOptions chargeParticle() {
        return ParticleTypes.REVERSE_PORTAL;
    }

    @Override
    public void unlock(ServerLevel level, ServerPlayer player) {
        DomainKnowledge.grant(level, player, domain(), ParticleTypes.DRAGON_BREATH, domain().getCastSound());
    }
}
