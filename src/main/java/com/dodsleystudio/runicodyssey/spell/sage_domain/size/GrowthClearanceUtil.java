package com.dodsleystudio.runicodyssey.spell.sage_domain.size;

import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

public final class GrowthClearanceUtil {
    private static final double EDGE = 1.0E-3D;

    public record Obstruction(BlockPos pos, BlockState state, double hardness) {}

    private GrowthClearanceUtil() {}

    public static boolean isExempt(ServerPlayer player) {
        return player.isCreative() || player.isSpectator();
    }

    public static AABB finalBox(ServerPlayer player, SizeProfile profile) {
        EntityDimensions size = player.getDefaultDimensions(Pose.STANDING).scale((float) (1.0D + profile.scale()));
        return size.makeBoundingBox(player.position());
    }

    public static AABB currentBox(ServerPlayer player) {
        return player.getDimensions(Pose.STANDING).makeBoundingBox(player.position());
    }

    public static List<Obstruction> obstructions(ServerLevel level, ServerPlayer player, AABB box) {
        BlockPos min = BlockPos.containing(box.minX + EDGE, box.minY + EDGE, box.minZ + EDGE);
        BlockPos max = BlockPos.containing(box.maxX - EDGE, box.maxY - EDGE, box.maxZ - EDGE);
        VoxelShape bodyShape = Shapes.create(box);

        List<Obstruction> found = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            BlockState state = LoadedChunkUtil.getBlockState(level, pos);
            if (state == null || state.is(ModBlocks.SPELL_ICE)) continue; // Spell ice is broken instantly instead

            VoxelShape shape = state.getCollisionShape(level, pos);
            if (shape.isEmpty()) continue;
            if (!Shapes.joinIsNotEmpty(shape.move(pos.getX(), pos.getY(), pos.getZ()), bodyShape, BooleanOp.AND)) continue;

            found.add(new Obstruction(pos.immutable(), state, hardnessOf(level, player, pos, state)));
        }
        return found;
    }

    public static double totalHardness(List<Obstruction> obstructions) {
        double total = 0.0D;
        for (Obstruction obstruction : obstructions) {
            total += obstruction.hardness();
        }
        return total;
    }

    // Unbreakable and protected blocks count as infinitely hard, so they always overpower the growth
    private static double hardnessOf(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state) {
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0.0F || !level.mayInteract(player, pos)) return Double.POSITIVE_INFINITY;
        return hardness;
    }

    public static void crush(ServerPlayer player) {
        player.hurt(player.damageSources().cramming(), player.getMaxHealth() * 100.0F);

        // Only reached alive if something like a totem saved them, and they must not be left stuck in the wall
        if (player.isAlive()) {
            player.removeEffect(ModSpellEffects.MEGAMORPHED);
            SizeModifierUtil.clear(player, false);
        }
    }
}
