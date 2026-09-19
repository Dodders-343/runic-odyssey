package com.dodsleystudio.doddercraft.spell.events;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.spell.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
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
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.*;

@EventBusSubscriber(modid = Doddercraft.MODID)
public class BubbleEvents {

    public enum FluidMode { WATER, LAVA }

    private record BubbleState(FluidMode mode, int amplifier, Map<BlockPos, BlockState> hollowed) {}

    private static final int BASE_RADIUS = 3;
    private static final double DRIP_CHANCE_PER_TICK = 0.05;
    private static final Map<UUID, BubbleState> active = new HashMap<>();

    // === Event handlers ===

    @SubscribeEvent
    public static void onAdded(MobEffectEvent.Added event) {
        MobEffectInstance effectInstance = event.getEffectInstance();
        MobEffect effect = effectInstance.getEffect().value();
        LivingEntity entity = event.getEntity();
        int amplifier = effectInstance.getAmplifier();


        if (effect == ModEffects.WATER_BUBBLE.get()) {
            start(entity, FluidMode.WATER, amplifier);
        } else if (effect == ModEffects.LAVA_BUBBLE.get()) {
            start(entity, FluidMode.LAVA, amplifier);
        }
    }

    @SubscribeEvent
    public static void onRemoved(MobEffectEvent.Remove event) {
        if (event.getEffectInstance() == null) return;

        MobEffect effect = event.getEffectInstance().getEffect().value();
        LivingEntity entity = event.getEntity();

        if (effect == ModEffects.WATER_BUBBLE.get() || effect == ModEffects.LAVA_BUBBLE.get()) {
            stop(entity);
        }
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
            LivingEntity entity = resolveEntity(bubbleBlock.getKey());

            if (entity == null || !entity.isAlive() || !(entity.level() instanceof ServerLevel level)) {
                if (entity != null && entity.level() instanceof ServerLevel level) {
                    restoreAll(level, bubbleBlock.getValue().hollowed());
                }
                bubbleBlocks.remove();
                continue;
            }

            updateBubble(level, entity, bubbleBlock.getValue());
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
            Holder<MobEffect> opposing = (existing.mode() == FluidMode.WATER)
                    ? ModEffects.WATER_BUBBLE
                    : ModEffects.LAVA_BUBBLE;
            entity.removeEffect(opposing);
        }

        active.put(entity.getUUID(), new BubbleState(mode, amplifier, new HashMap<>()));
    }

    private static void stop(LivingEntity entity) {
        BubbleState state = active.remove(entity.getUUID());
        if (state != null && entity.level() instanceof ServerLevel level) {
            restoreAll(level, state.hollowed());
        }
    }

    private static void resync(Player entity) {
        if (!(entity instanceof ServerPlayer player)) return;

        MobEffectInstance water = player.getEffect(ModEffects.WATER_BUBBLE);
        MobEffectInstance lava = player.getEffect(ModEffects.LAVA_BUBBLE);

        if (water != null) {
            start(player, FluidMode.WATER, water.getAmplifier());
        } else if (lava != null) {
            start(player, FluidMode.LAVA, lava.getAmplifier());
        } else {
            stop(player);
        }
    }

    private static LivingEntity resolveEntity(UUID uuid) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return null;

        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity instanceof LivingEntity living) return living;
        }
        return null;
    }

    private static void updateBubble(ServerLevel level, LivingEntity entity, BubbleState state) {
        Map<BlockPos, BlockState> tracked = state.hollowed();
        Set<BlockPos> desired = computeBubblePositions(entity.blockPosition(), getRadius(state.amplifier()));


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

    private static Set<BlockPos> computeBubblePositions(BlockPos center, int radius) {
        Set<BlockPos> positions = new HashSet<>();
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (x * x + y * y + z * z <= radius * radius) {
                        positions.add(center.offset(x, y, z));
                    }
                }
            }
        }
        return positions;
    }
}