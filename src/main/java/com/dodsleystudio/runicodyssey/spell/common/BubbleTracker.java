package com.dodsleystudio.runicodyssey.spell.common;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.*;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class BubbleTracker {
    private enum FluidMode {
        WATER(ModSpellEffects.WATER_BUBBLE),
        LAVA(ModSpellEffects.LAVA_BUBBLE);

        private final Holder<MobEffect> effect;

        FluidMode(Holder<MobEffect> effect) {
            this.effect = effect;
        }

        Holder<MobEffect> effect() {
            return effect;
        }
    }

    private record BubbleState(FluidMode mode, int amplifier, Map<BlockPos, BlockState> hollowed) {}

    private static final int BASE_RADIUS = 3;
    private static final Map<UUID, BubbleState> active = new HashMap<>();

    // === Event handlers ===

    @SubscribeEvent
    public static void onAdded(MobEffectEvent.Added event) {
        MobEffectInstance effectInstance = event.getEffectInstance();
        MobEffect effect = effectInstance.getEffect().value();
        LivingEntity entity = event.getEntity();
        int amplifier = effectInstance.getAmplifier();


        if (effect == ModSpellEffects.WATER_BUBBLE.get()) {
            start(entity, FluidMode.WATER, amplifier);
        } else if (effect == ModSpellEffects.LAVA_BUBBLE.get()) {
            start(entity, FluidMode.LAVA, amplifier);
        }
    }

    @SubscribeEvent
    public static void onExpired(MobEffectEvent.Expired event) {
        stopIfBubbleEffect(event);
    }

    @SubscribeEvent
    public static void onRemoved(MobEffectEvent.Remove event) {
        stopIfBubbleEffect(event);
    }

    @SubscribeEvent
    public static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        resync(event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        resync(event.getEntity());
    }

    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof LivingEntity living) {
            stop(living);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (active.isEmpty()) return;

        Iterator<Map.Entry<UUID, BubbleState>> bubbleBlocks = active.entrySet().iterator();
        while (bubbleBlocks.hasNext()) {
            Map.Entry<UUID, BubbleState> bubbleBlock = bubbleBlocks.next();
            BubbleState state = bubbleBlock.getValue();
            LivingEntity entity = EntityLookupUtil.resolveLivingEntity(bubbleBlock.getKey());

            // Also ends the bubble if its effect is gone, however it was removed (safety net for onExpired/onRemoved)
            boolean bubbleEnded = entity == null || !entity.isAlive() || !entity.hasEffect(state.mode().effect());

            if (bubbleEnded || !(entity.level() instanceof ServerLevel level)) {
                if (entity != null && entity.level() instanceof ServerLevel level) {
                    restoreAll(level, state.hollowed());
                }
                bubbleBlocks.remove();
                continue;
            }

            updateBubble(level, entity, state);
        }
    }

    // === Effect Logic ===
    private static int getRadius(int amplifier) {
        return BASE_RADIUS + (2 * amplifier);
    }

    private static void start(LivingEntity entity, FluidMode mode, int amplifier) {
        BubbleState existing = active.get(entity.getUUID());

        if (existing != null && existing.mode() == mode) {
            if (existing.amplifier() != amplifier) {
                active.put(entity.getUUID(), new BubbleState(mode, amplifier, existing.hollowed()));
            }
            return;
        }

        if (existing != null) {
            // Switching bubble type: remove the other bubble's effect
            entity.removeEffect(existing.mode().effect());
        }

        active.put(entity.getUUID(), new BubbleState(mode, amplifier, new HashMap<>()));
    }

    private static void stopIfBubbleEffect(MobEffectEvent event) {
        MobEffectInstance effectInstance = event.getEffectInstance();
        if (effectInstance == null) return;

        if (effectInstance.is(ModSpellEffects.WATER_BUBBLE) || effectInstance.is(ModSpellEffects.LAVA_BUBBLE)) {
            stop(event.getEntity());
        }
    }

    private static void stop(LivingEntity entity) {
        BubbleState state = active.remove(entity.getUUID());
        if (state != null && entity.level() instanceof ServerLevel level) {
            restoreAll(level, state.hollowed());
        }
    }

    private static void resync(Player entity) {
        if (!(entity instanceof ServerPlayer player)) return;

        MobEffectInstance water = player.getEffect(ModSpellEffects.WATER_BUBBLE);
        MobEffectInstance lava = player.getEffect(ModSpellEffects.LAVA_BUBBLE);

        if (water != null) {
            start(player, FluidMode.WATER, water.getAmplifier());
        } else if (lava != null) {
            start(player, FluidMode.LAVA, lava.getAmplifier());
        } else {
            stop(player);
        }
    }

    private static void updateBubble(ServerLevel level, LivingEntity entity, BubbleState state) {
        Map<BlockPos, BlockState> tracked = state.hollowed();
        Set<BlockPos> desired = SphereAoeUtil.computeSpherePositions(entity.blockPosition(), getRadius(state.amplifier()));

        Iterator<Map.Entry<BlockPos, BlockState>> it = tracked.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BlockPos, BlockState> entry = it.next();
            if (!desired.contains(entry.getKey())) {
                restoreBlock(level, entry.getKey(), entry.getValue());
                it.remove();
            }
        }

        for (BlockPos pos : desired) {
            if (tracked.containsKey(pos)) continue;

            BlockState current = level.getBlockState(pos);
            if (!isTargetFluidState(current.getFluidState(), state.mode())) continue;

            tracked.put(pos, current);

            if (isWaterloggable(current)) {
                level.setBlock(pos, current.setValue(BlockStateProperties.WATERLOGGED, false), Block.UPDATE_CLIENTS);
            } else if (isPureFluidBlock(current)) {
                level.setBlock(pos, ModBlocks.SPELL_AIR.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    private static boolean isTargetFluidState(FluidState fluidState, FluidMode mode) {
        return mode == FluidMode.WATER
                ? fluidState.is(FluidTags.WATER)
                : fluidState.is(FluidTags.LAVA);
    }

    private static boolean isWaterloggable(BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED)
                && state.getValue(BlockStateProperties.WATERLOGGED);
    }

    private static boolean isPureFluidBlock(BlockState state) {
        return state.getBlock() instanceof LiquidBlock
                || state.getBlock() instanceof BucketPickup;
    }

    private static void restoreBlock(ServerLevel level, BlockPos pos, BlockState original) {
        BlockState currentAtPos = level.getBlockState(pos);

        if (isWaterloggable(original)) {
            if (currentAtPos.getBlock() == original.getBlock() && currentAtPos.hasProperty(BlockStateProperties.WATERLOGGED)) {
                level.setBlock(pos, currentAtPos.setValue(BlockStateProperties.WATERLOGGED, true), Block.UPDATE_CLIENTS);
            }
        } else {
            if (currentAtPos.is(ModBlocks.SPELL_AIR.get())) {
                level.setBlock(pos, original, Block.UPDATE_CLIENTS);
            }
        }
    }

    private static void restoreAll(ServerLevel level, Map<BlockPos, BlockState> hollowed) {
        for (Map.Entry<BlockPos, BlockState> entry : hollowed.entrySet()) {
            restoreBlock(level, entry.getKey(), entry.getValue());
        }
    }
}