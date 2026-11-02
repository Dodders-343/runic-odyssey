package com.dodsleystudio.runicodyssey.spell.sage_domain.size;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.sage_domain.size.GrowthClearanceUtil.Obstruction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class GrowthClearanceTracker {
    private static final double PRESSURE_FRACTION = 0.5D;

    private static final class Session {
        double pool;
        int ticksLeft = SizeTransitionTracker.TRANSITION_TICKS + 1;

        Session(double pool) {
            this.pool = pool;
        }
    }

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    // Returns false if the player was crushed, in which case the size change must not be applied
    public static boolean begin(ServerPlayer player, SizeProfile profile) {
        double pool = profile.hardnessPool();
        if (pool <= 0.0D || GrowthClearanceUtil.isExempt(player)) return true;

        ServerLevel level = player.serverLevel();
        double demand = GrowthClearanceUtil.totalHardness(
                GrowthClearanceUtil.obstructions(level, player, GrowthClearanceUtil.finalBox(player, profile)));
        if (demand <= 0.0D) return true;

        float pressure = (float) (player.getMaxHealth() * PRESSURE_FRACTION * (demand / pool));
        if (demand > pool || pressure >= player.getHealth()) {
            GrowthClearanceUtil.crush(player);
            return false;
        }

        player.invulnerableTime = 0;
        player.hurt(player.damageSources().inWall(), pressure);
        SESSIONS.put(player.getUUID(), new Session(pool));
        return true;
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (SESSIONS.isEmpty()) return;

        Iterator<Map.Entry<UUID, Session>> it = SESSIONS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Session> entry = it.next();
            Session session = entry.getValue();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());

            if (player == null || !player.isAlive() || GrowthClearanceUtil.isExempt(player) || --session.ticksLeft < 0) {
                it.remove();
                continue;
            }

            ServerLevel level = player.serverLevel();
            List<Obstruction> blockers = GrowthClearanceUtil.obstructions(level, player, GrowthClearanceUtil.currentBox(player));
            double cost = GrowthClearanceUtil.totalHardness(blockers);

            // Only possible if the world changed since the cast, e.g. blocks were placed around the growing player
            if (cost > session.pool) {
                GrowthClearanceUtil.crush(player);
                it.remove();
                continue;
            }

            for (Obstruction blocker : blockers) {
                // Broken like a bare-handed punch: items only drop if the block needs no tool for them
                level.destroyBlock(blocker.pos(), !blocker.state().requiresCorrectToolForDrops(), player);
            }
            session.pool -= cost;
        }
    }
}
