package com.dodsleystudio.runicodyssey.spell.common.summon;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.common.EntityLookupUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class SummonTracker {
    private static final int CHECK_INTERVAL = 10;

    private static final Set<UUID> SUMMONS = new HashSet<>();
    private static int tickCounter = 0;

    static void register(Entity summon) {
        SUMMONS.add(summon.getUUID());
    }

    public static void dismissAll(UUID ownerId) {
        Iterator<UUID> it = SUMMONS.iterator();
        while (it.hasNext()) {
            LivingEntity summon = EntityLookupUtil.resolveLivingEntity(it.next());
            if (summon == null) continue;

            Optional<SummonData> data = SummonUtil.getData(summon);
            if (data.isPresent() && data.get().ownerId().equals(ownerId)) {
                it.remove();
                dismiss(summon);
            }
        }
    }

    private static void dismiss(LivingEntity summon) {
        if (summon.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.POOF, summon.getX(), summon.getY() + summon.getBbHeight() / 2.0D, summon.getZ(),
                    12, 0.3D, 0.3D, 0.3D, 0.02D);
            level.sendParticles(ParticleTypes.PORTAL, summon.getX(), summon.getY() + summon.getBbHeight() / 2.0D, summon.getZ(),
                    6, 0.3D, 0.3D, 0.3D, 0.02D);
        }
        summon.discard();
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (SUMMONS.isEmpty() || ++tickCounter % CHECK_INTERVAL != 0) return;

        MinecraftServer server = event.getServer();
        Iterator<UUID> it = SUMMONS.iterator();
        while (it.hasNext()) {
            LivingEntity summon = EntityLookupUtil.resolveLivingEntity(it.next());

            // Dead, removed or unloaded: a summon in an unloaded chunk is picked up again when it rejoins the level
            Optional<SummonData> data = summon == null || !summon.isAlive() ? Optional.empty() : SummonUtil.getData(summon);
            if (data.isEmpty()) {
                it.remove();
                continue;
            }

            ServerPlayer owner = server.getPlayerList().getPlayer(data.get().ownerId());
            if (owner == null || !owner.isAlive() || summon.level().getGameTime() >= data.get().expiresAt()) {
                it.remove();
                dismiss(summon);
            }
        }
    }
}
