package com.dodsleystudio.doddercraft.spell.util;

import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.block.events.SpellIceEventScheduler;
import com.dodsleystudio.doddercraft.spell.ModSpellEffects;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FrostDomainUtil {
    /**The basic mid-casting VFX and SFX for spells of the FROST domain.*/
    public static void basicFrostOnCastTick(ServerLevel level, Player caster, float progress, int elapsedTicks) {
        int particleCount = 1 + (int) (progress * 3.0F);

        Vec3 handPosition = SpellUtil.getHandPosition(caster);
        level.sendParticles(ParticleTypes.SNOWFLAKE, handPosition.x, handPosition.y, handPosition.z, particleCount,
                0.15D, 0.25D, 0.15D, 0.01D
        );

        SoundShapeUtil.risingOverTime(level, SoundEvents.BREEZE_CHARGE, handPosition, elapsedTicks, progress);
    }

    /** Always call this in Pre-tick check contexts.
     * Is called post-tick, freezing can never actually reach the maximum value for the entity.
     **/
    public static void applyArtificialFreeze(LivingEntity entity, int increment) {
        int ticksToFreeze = entity.getTicksRequiredToFreeze();
        int current = entity.getTicksFrozen();

        entity.setTicksFrozen(Math.min(current + increment, ticksToFreeze));
        entity.setIsInPowderSnow(true);
    }

    /**
     * Encases {@code livingEntity} in spell ice, replacing only the blocks in its bounding
     * box that are safe to overwrite (see {@link #canEncaseInIce}) so solid terrain the
     * entity merely clips into is left untouched. Original states are tracked via
     * {@link SpellIceEventScheduler#trackIce} for later restoration.
     *
     * @param livingEntity the entity to encase.
     */
    public static void encaseInSpellIce(LivingEntity livingEntity) {
        ServerLevel level = (ServerLevel) livingEntity.level();
        AABB box = livingEntity.getBoundingBox();

        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockPos immutablePos = pos.immutable();
            BlockState original = level.getBlockState(immutablePos);

            if (!canEncaseInIce(original)) continue;

            level.setBlockAndUpdate(immutablePos, ModBlocks.SPELL_ICE.get().defaultBlockState());
            SpellIceEventScheduler.trackIce(level, immutablePos, original);
        }

        livingEntity.addEffect(new MobEffectInstance(ModSpellEffects.FROZEN, 100, 0, false, false, false));
    }

    /**
     * Whether a block is safe for spell ice to take over — empty space or fluid, never
     * solid terrain, so an entity's bounding box clipping into a wall/floor at the edges
     * doesn't cause spell ice to eat part of the environment.
     */
    private static boolean canEncaseInIce(BlockState state) {
        return state.isAir() || !state.getFluidState().isEmpty();
    }
}