package com.dodsleystudio.runicodyssey.mixin;

import com.dodsleystudio.runicodyssey.spell.flame_domain.TrailblazingEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LiquidBlock.class)
public class LiquidBlockMixin {
    // Just above the water, so a runner stays dry. Vanilla's half-block surface would leave them swimming
    @Unique
    private static final VoxelShape runicOdyssey$SURFACE = Block.box(0, 0, 0, 16, 15, 16);

    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    private void runicOdyssey$runOnWater(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context,
                                         CallbackInfoReturnable<VoxelShape> cir) {
        // Only still surface water, and only from above: there is no climbing out onto it
        if (state.getValue(LiquidBlock.LEVEL) == 0
                && state.getFluidState().is(FluidTags.WATER)
                && context instanceof EntityCollisionContext entityContext
                && entityContext.getEntity() instanceof LivingEntity entity
                && context.isAbove(runicOdyssey$SURFACE, pos, false)
                && level.getFluidState(pos.above()).isEmpty()
                && TrailblazingEffect.canRunOnWater(entity)) {
            cir.setReturnValue(runicOdyssey$SURFACE);
        }
    }
}
