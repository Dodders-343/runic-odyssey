package com.dodsleystudio.runicodyssey.spell.sage_domain.unlocks;

import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.sage_domain.DomainKnowledge;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class FlameUnlock implements DomainUnlock {
    private static final int REQUIRED_FLAMES = 4;
    private static final int IGNITE_AFTER_TICKS = 60; // Three seconds into the cast
    private static final int BURN_SECONDS = 8; // Outlasts the rest of the cast


    @Override
    public SpellDomain domain() {
        return SpellDomain.FLAME;
    }

    @Override
    public boolean isAttemptable(ServerLevel level, ServerPlayer player) {
        return level.dimension() == Level.NETHER && !findFlames(level, player).isEmpty();
    }

    @Override
    public ParticleOptions chargeParticle() {
        return ParticleTypes.SMALL_FLAME;
    }

    @Override
    public void onChargeTick(ServerLevel level, ServerPlayer player) {
        if (player.getTicksUsingItem() == IGNITE_AFTER_TICKS && findFlames(level, player).size() >= REQUIRED_FLAMES) {
            player.igniteForSeconds(BURN_SECONDS);
        }
    }

    @Override
    public void unlock(ServerLevel level, ServerPlayer player) {
        // Rescanned in the same tick as isAttemptable, so this finds the same flames
        List<BlockPos> flames = findFlames(level, player);

        for (BlockPos pos : flames) {
            BlockState state = level.getBlockState(pos);

            if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            } else if (state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE)) {
                level.setBlockAndUpdate(pos, state.setValue(CampfireBlock.LIT, false));
            }

            level.playSound(null, pos.getX(), pos.getY(), pos.getZ(),
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.75F, 1.0F);
        }

        if (flames.size() >= REQUIRED_FLAMES) {
            DomainKnowledge.grant(level, player, domain(), ParticleTypes.FLAME, domain().getCastSound());
        } else {
            DomainUnlocks.playDefaultSound(level, player);
            player.displayClientMessage(
                    Component.translatable("message.runic_odyssey.unlock_flame_domain.failure"),
                    true
            );
        }
    }

    private List<BlockPos> findFlames(ServerLevel level, ServerPlayer player) {
        List<BlockPos> matches = new ArrayList<>();
        BlockPos origin = player.blockPosition();

        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-2, -2, -2),
                origin.offset(2, 2, 2))) {

            BlockState state = level.getBlockState(pos);

            boolean isFire = state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE);
            boolean isLitCampfire = (state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE))
                    && state.getValue(CampfireBlock.LIT);

            if (isFire || isLitCampfire) {
                matches.add(pos.immutable());
            }
        }

        return matches;
    }
}
