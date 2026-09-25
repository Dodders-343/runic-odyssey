package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.data.SpellDomain;
import com.dodsleystudio.doddercraft.spell.events.TunnelBoreEventScheduler;
import com.dodsleystudio.doddercraft.spell.util.SpellUtil;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class TunnelBoreSpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 40;
    private static final int CASTING_TIME = 20;
    private static final double RANGE = 10.0D;
    private static final int DEPTH = 3;
    private static final int TICK_DELAY_PER_BLOCK = 1;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        HitResult hit = player.pick(RANGE, 1.0F, false);

        if (hit.getType() != HitResult.Type.BLOCK) {
            return; // nothing in range, spell fizzles
        }

        BlockHitResult blockHit = (BlockHitResult) hit;
        BlockPos center = blockHit.getBlockPos();
        Direction face = blockHit.getDirection();

        List<BlockPos> targets = getTunnel(level, center, face, power);

        int tick = 0;
        for (BlockPos pos : targets) {
            TunnelBoreEventScheduler.schedule(level, pos, player, tick);
            tick += TICK_DELAY_PER_BLOCK;
        }
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        float progress = getCastingProgress(power, remainingUseDuration);

        int particleCount = 1 + (int) (progress * 3.0F);

        Vec3 handPosition = SpellUtil.getHandPosition(caster);

        DustParticleOptions stoneDust = new DustParticleOptions(new Vector3f(0.6902F, 0.7529F, 0.7804F), 1.2F);
        level.sendParticles(stoneDust, handPosition.x, handPosition.y, handPosition.z, particleCount,
                0.15D, 0.25D, 0.15D, 0.01D
        );

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.DEEPSLATE_BREAK, handPosition, elapsedTicks, progress, 2);
    }

    @Override
    public boolean canCastIn(ServerLevel level) {
        return true;
    }

    @Override
    public int getCost(int power) {
        return COST;
    }

    @Override
    public int getCooldown(int power) {
        return COOLDOWN;
    }

    @Override
    public int getCastingTime(int power) {
        return CASTING_TIME;
    }

    @Override
    public double getTargetingRange(int power) {
        return RANGE;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("spell.doddercraft.tunnel_bore_spell").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.STONE;
    }

    private static List<BlockPos> getTunnel(ServerLevel level, BlockPos center, Direction face, int power) {
        List<BlockPos> result = new ArrayList<>();

        Direction[] axes = getPerpendicularAxes(face.getAxis());
        Direction axisA = axes[0];
        Direction axisB = axes[1];

        Direction into = face.getOpposite();
        int maxDepth = calculateDepth(power);

        for (int depth = 0; depth < maxDepth; depth++) {
            BlockPos layerCenter = center.relative(into, depth);

            if (!level.isInWorldBounds(layerCenter)) break;

            List<BlockPos> layerBlocks = getLayerBlocks(level, layerCenter, axisA, axisB);

            // Stops on a fully open layer, no more blocks to break.
            if (layerBlocks == null) break;

            result.addAll(layerBlocks);
        }

        return result;
    }

    private static Direction[] getPerpendicularAxes(Direction.Axis hitAxis) {
        return switch (hitAxis) {
            case X -> new Direction[] { Direction.UP, Direction.NORTH };
            case Y -> new Direction[] { Direction.NORTH, Direction.EAST };
            case Z -> new Direction[] { Direction.UP, Direction.EAST };
        };
    }

    private static int calculateDepth(int power) {
        return DEPTH * power;
    }

    private static List<BlockPos> getLayerBlocks(ServerLevel level, BlockPos layerCenter, Direction axisA, Direction axisB) {
        List<BlockPos> layerBlocks = new ArrayList<>(9);

        int fluidOrAirBlockCount = 0;
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                BlockPos currentPos = layerCenter.relative(axisA, a).relative(axisB, b);
                BlockState currentState = level.getBlockState(currentPos);

                // Count air blocks and liquid blocks, if a layer is entirely composed of them, don't continue
                if (currentState.isAir() || !currentState.getFluidState().isEmpty()) {
                    fluidOrAirBlockCount++;
                    continue;
                }

                layerBlocks.add(currentPos);
            }
        }

        return fluidOrAirBlockCount >= 9 ? null : layerBlocks;
    }
}