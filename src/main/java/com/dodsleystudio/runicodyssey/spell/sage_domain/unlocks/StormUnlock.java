package com.dodsleystudio.runicodyssey.spell.sage_domain.unlocks;

import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.sage_domain.DomainKnowledge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;

public class StormUnlock implements DomainUnlock {

    @Override
    public SpellDomain domain() {
        return SpellDomain.STORM;
    }

    @Override
    public boolean isAttemptable(ServerLevel level, ServerPlayer player) {
        if (!level.isThundering()) {
            return false;
        }

        BlockPos pos = player.blockPosition();
        boolean isHighUp = pos.getY() >= 100;

        return player.isInWaterOrRain() && isHighUp;
    }

    @Override
    public ParticleOptions chargeParticle() {
        return ParticleTypes.ELECTRIC_SPARK;
    }

    @Override
    public void unlock(ServerLevel level, ServerPlayer player) {
        DomainKnowledge.grant(level, player, domain(), ParticleTypes.ELECTRIC_SPARK, domain().getCastSound());

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
        assert lightning != null;
        lightning.moveTo(player.getX(), player.getY(), player.getZ());
        lightning.setVisualOnly(true);
        level.addFreshEntity(lightning);
    }
}
