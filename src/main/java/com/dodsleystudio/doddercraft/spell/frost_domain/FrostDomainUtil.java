package com.dodsleystudio.doddercraft.spell.frost_domain;

import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.spell.common.CastVisualUtil;
import com.dodsleystudio.doddercraft.spell.common.LoadedChunkUtil;
import com.dodsleystudio.doddercraft.spell.registry.ModSpellEffects;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class FrostDomainUtil {
    /**The basic mid-casting VFX and SFX for spells of the FROST domain.*/
    public static void basicFrostOnCastTick(ServerLevel level, Player caster, float progress, int elapsedTicks) {
        Vec3 handPosition = CastVisualUtil.handCharge(level, caster, ParticleTypes.SNOWFLAKE, progress);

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
     * {@link SpellIceTracker#trackIce} for later restoration.
     *
     * @param target the entity to encase.
     */
    // Naming the owner as the attacker is what makes kills drop XP and loot for them, as with any player damage.
    public static DamageSource freezeDamageSource(LivingEntity target, @Nullable Entity owner) {
        DamageSource freeze = target.damageSources().freeze();
        return owner != null ? new DamageSource(freeze.typeHolder(), null, owner) : freeze;
    }

    public static void thawEntity(LivingEntity entity) {
        entity.removeEffect(ModSpellEffects.FROZEN);
        entity.setTicksFrozen(0);
    }

    public static void encaseInSpellIce(LivingEntity livingEntity) {
        encaseInSpellIce(livingEntity, null);
    }

    public static void encaseInSpellIce(LivingEntity livingEntity, @Nullable Entity owner) {
        ServerLevel level = (ServerLevel) livingEntity.level();
        AABB box = livingEntity.getBoundingBox();

        BlockPos min = BlockPos.containing(box.minX, box.minY, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);

        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockPos immutablePos = pos.immutable();
            BlockState original = LoadedChunkUtil.getBlockState(level, immutablePos);

            if (original == null || !canEncaseInIce(original)) continue;

            level.setBlockAndUpdate(immutablePos, ModBlocks.SPELL_ICE.get().defaultBlockState());
            SpellIceTracker.trackIce(level, immutablePos, original);
        }

        livingEntity.addEffect(new MobEffectInstance(ModSpellEffects.FROZEN, 100, 0, false, false, false));

        if (owner != null) {
            FrozenTracker.setOwner(livingEntity, owner.getUUID());
        }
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