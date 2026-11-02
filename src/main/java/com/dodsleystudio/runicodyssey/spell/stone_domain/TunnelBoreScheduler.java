package com.dodsleystudio.runicodyssey.spell.stone_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class TunnelBoreScheduler {
    private record PendingBreak(ServerLevel level, BlockPos pos, Player player, int executeAtTick) {}

    private static final List<PendingBreak> pending = new ArrayList<>();
    private static int currentTick = 0;

    public static void schedule(ServerLevel level, BlockPos pos, Player player, int delayTicks) {
        pending.add(new PendingBreak(level, pos, player, currentTick + delayTicks));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        currentTick++;
        if (pending.isEmpty()) return;

        Iterator<PendingBreak> it = pending.iterator();
        while (it.hasNext()) {
            PendingBreak task = it.next();
            if (task.executeAtTick() <= currentTick) {
                breakBlock(task.level(), task.pos(), task.player());
                it.remove();
            }
        }
    }

    private static void breakBlock(ServerLevel level, BlockPos pos, Player player) {
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.getDestroySpeed(level, pos) < 0) return;

        BlockEvent.BreakEvent breakEvent = new BlockEvent.BreakEvent(level, pos, state, player);
        NeoForge.EVENT_BUS.post(breakEvent);
        if (breakEvent.isCanceled()) return;

        ItemStack fakePickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        ItemStack fakeShovel = new ItemStack(Items.DIAMOND_SHOVEL);

        boolean destroy = false;
        if (fakePickaxe.isCorrectToolForDrops(state)) {
            Block.dropResources(state, level, pos, level.getBlockEntity(pos), player, fakePickaxe);
            destroy = true;
        } else if (fakeShovel.isCorrectToolForDrops(state)) {
            Block.dropResources(state, level, pos, level.getBlockEntity(pos), player, fakeShovel);
            destroy=true;
        }

        if (destroy) {
            level.destroyBlock(pos, false);
            level.levelEvent(2001, pos, Block.getId(state));
        }
    }
}