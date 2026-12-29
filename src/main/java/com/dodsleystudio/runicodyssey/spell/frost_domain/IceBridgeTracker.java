package com.dodsleystudio.runicodyssey.spell.frost_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.UUID;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class IceBridgeTracker {
    private static final int TICKS_PER_STEP = 1;

    record Slice(BlockPos middle, List<BlockPos> sides) {}

    private record Bridge(ServerLevel level, Deque<Slice> remaining, int extraThaw, UUID casterId, boolean endsAtLava) {}

    private static final List<Bridge> GROWING = new ArrayList<>();
    private static int tickCounter = 0;

    static void lay(ServerLevel level, List<Slice> slices, int extraThaw, UUID casterId, boolean endsAtLava) {
        Bridge bridge = new Bridge(level, new ArrayDeque<>(slices), extraThaw, casterId, endsAtLava);
        if (!slices.isEmpty()) {
            GROWING.add(bridge);
        } else if (endsAtLava) {
            warnOfLava(bridge);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (++tickCounter % TICKS_PER_STEP != 0) return;

        GROWING.removeIf(bridge -> !grow(bridge));
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        GROWING.clear();
    }

    private static boolean grow(Bridge bridge) {
        while (!bridge.remaining().isEmpty()) {
            Slice slice = bridge.remaining().poll();

            // Things may have changed since the cast, such as lava flowing closer
            if (!IceBridgeSpell.canUse(bridge.level(), slice.middle())) {
                if (IceBridgeSpell.isNearLava(bridge.level(), slice.middle())) {
                    warnOfLava(bridge);
                }
                return false;
            }

            // Terrain already in place takes no time to lay
            boolean placed = IceBridgeSpell.freeze(bridge.level(), slice.middle(), bridge.extraThaw(), bridge.casterId());
            for (BlockPos side : slice.sides()) {
                if (IceBridgeSpell.canUse(bridge.level(), side)) {
                    placed |= IceBridgeSpell.freeze(bridge.level(), side, bridge.extraThaw(), bridge.casterId());
                }
            }
            if (placed) break;
        }
        if (!bridge.remaining().isEmpty()) return true;

        // Said once the ice has grown as far as it can, rather than as it's cast
        if (bridge.endsAtLava()) {
            warnOfLava(bridge);
        }
        return false;
    }

    private static void warnOfLava(Bridge bridge) {
        Player caster = bridge.level().getPlayerByUUID(bridge.casterId());
        if (caster != null) {
            caster.displayClientMessage(Component.translatable("message.runic_odyssey.ice_bridge_lava"), true);
        }
    }
}
