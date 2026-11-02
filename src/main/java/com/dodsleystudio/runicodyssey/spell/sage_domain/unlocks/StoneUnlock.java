package com.dodsleystudio.runicodyssey.spell.sage_domain.unlocks;

import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.sage_domain.DomainKnowledge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

public class StoneUnlock implements DomainUnlock {

    @Override
    public SpellDomain domain() {
        return SpellDomain.STONE;
    }

    @Override
    public boolean isAttemptable(ServerLevel level, ServerPlayer player) {
        if (level.dimension() != Level.OVERWORLD) { return false; }

        BlockPos pos = player.blockPosition();
        if (level.canSeeSky(pos)) { return false; }

        // Stone unlocks just above bedrock level (-60 to -64)
        return pos.getY() <= -59;
    }

    @Override
    public ParticleOptions chargeParticle() {
        return ParticleTypes.ASH;
    }

    @Override
    public void unlock(ServerLevel level, ServerPlayer player) {
        DustParticleOptions stoneDust = new DustParticleOptions(
                new Vector3f(0.55F, 0.55F, 0.55F), // stone-gray
                1.2F
        );
        DomainKnowledge.grant(level, player, domain(), stoneDust, domain().getCastSound());
    }
}
