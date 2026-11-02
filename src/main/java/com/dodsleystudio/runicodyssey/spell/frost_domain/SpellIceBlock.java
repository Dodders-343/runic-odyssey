package com.dodsleystudio.runicodyssey.spell.frost_domain;

import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class SpellIceBlock extends IceBlock {

    public SpellIceBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                              @Nullable BlockEntity blockEntity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, blockEntity, tool);

        if (level instanceof ServerLevel serverLevel) {
            BlockState meltResult = SpellIceTracker.getTrackedMeltResult(serverLevel, pos);
            if (meltResult != null) {
                serverLevel.setBlockAndUpdate(pos, meltResult);
                SpellIceTracker.untrackIce(serverLevel, pos);
            }
        }
    }

    @Override
    protected void melt(BlockState state, Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            BlockState meltResult = SpellIceTracker.getTrackedMeltResult(serverLevel, pos);
            if (meltResult != null) {
                SpellIceTracker.untrackIce(serverLevel, pos);
                level.setBlockAndUpdate(pos, meltResult);
                level.neighborChanged(pos, meltResult.getBlock(), pos);
                return;
            }
        }
        super.melt(state, level, pos);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // Collision is active apart from an entity that is "Frozen" inside it
        if (context instanceof EntityCollisionContext entityContext) {
            Entity entity = entityContext.getEntity();

            if (entity instanceof LivingEntity livingEntity && livingEntity.hasEffect(ModSpellEffects.FROZEN)) {
                return Shapes.empty();
            }
        }

        return super.getCollisionShape(state, level, pos, context);
    }
}