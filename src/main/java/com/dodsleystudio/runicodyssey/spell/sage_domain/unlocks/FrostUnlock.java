package com.dodsleystudio.runicodyssey.spell.sage_domain.unlocks;

import com.dodsleystudio.runicodyssey.biome.ModBiomeTags;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.frost_domain.FrostDomainUtil;
import com.dodsleystudio.runicodyssey.spell.sage_domain.DomainKnowledge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;

import static com.dodsleystudio.runicodyssey.util.PlayerUtil.isWearingLeather;

public class FrostUnlock implements DomainUnlock {

    @Override
    public SpellDomain domain() {
        return SpellDomain.FROST;
    }

    @Override
    public boolean isAttemptable(ServerLevel level, ServerPlayer player) {
        boolean isWearingAnyLeather = isWearingLeather(player, EquipmentSlot.HEAD)
                || isWearingLeather(player, EquipmentSlot.CHEST)
                || isWearingLeather(player, EquipmentSlot.LEGS)
                || isWearingLeather(player, EquipmentSlot.FEET);

        BlockPos pos = player.blockPosition();
        boolean isInFrostUnlockableBiome = level.getBiome(pos).is(ModBiomeTags.FROST_DOMAIN_UNLOCKABLE);
        boolean isHighUp = pos.getY() >= 100;

        return !isWearingAnyLeather
                && isInFrostUnlockableBiome
                && isHighUp;
    }

    @Override
    public ParticleOptions chargeParticle() {
        return ParticleTypes.SNOWFLAKE;
    }

    @Override
    public void onChargeTick(ServerLevel level, ServerPlayer player) {
        FrostDomainUtil.applyArtificialFreeze(player, 4);
    }

    @Override
    public void unlock(ServerLevel level, ServerPlayer player) {
        DomainKnowledge.grant(level, player, domain(), ParticleTypes.SMALL_GUST, domain().getCastSound());
    }
}
