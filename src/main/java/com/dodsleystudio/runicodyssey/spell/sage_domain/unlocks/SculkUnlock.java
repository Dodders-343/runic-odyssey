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
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;

public class SculkUnlock implements DomainUnlock {

    @Override
    public SpellDomain domain() {
        return SpellDomain.SCULK;
    }

    @Override
    public boolean isAttemptable(ServerLevel level, ServerPlayer player) {
        if (level.dimension() != Level.OVERWORLD) {
            return false;
        }

        BlockPos pos = player.blockPosition();
        if (!level.getBiome(pos).is(Biomes.DEEP_DARK)) {
            return false;
        }

        return PlayerUtil.isInsideStructure(level, player, BuiltinStructures.ANCIENT_CITY);
    }

    @Override
    public ParticleOptions chargeParticle() {
        return ParticleTypes.OMINOUS_SPAWNING;
    }

    @Override
    public void unlock(ServerLevel level, ServerPlayer player) {
        DomainKnowledge.grant(level, player, domain(), ParticleTypes.SCULK_SOUL, domain().getCastSound());
    }
}
