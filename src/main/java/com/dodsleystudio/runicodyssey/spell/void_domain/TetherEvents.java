package com.dodsleystudio.runicodyssey.spell.void_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class TetherEvents {

    @SubscribeEvent
    public static void onExpired(MobEffectEvent.Expired event) {
        if (isNotTetherEffect(event)) return;

        if (!(event.getEntity() instanceof LivingEntity target) || target.level().isClientSide) {
            return;
        }

        // Finding the arrival spot can load chunks, which is queued until after the entity tick finishes
        MinecraftServer server = target.getServer();
        if (server == null) return;
        server.execute(() -> {
            if (target.isAlive() && !target.isRemoved()) {
                TeleportUtil.returnHome(target, ModSpellEffects.OVERWORLD_TETHER);
            }
        });
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        Player player = event.getEntity();
        if (event.getTo() == Level.OVERWORLD && player.hasEffect(ModSpellEffects.OVERWORLD_TETHER)) {
            player.removeEffect(ModSpellEffects.OVERWORLD_TETHER);
        }
    }

    @SubscribeEvent
    public static void onRemoved(MobEffectEvent.Remove event) {
        // intentionally empty, just let the tether lapse here
    }

    private static boolean isNotTetherEffect(MobEffectEvent event) {
        return event.getEffectInstance() == null || !event.getEffectInstance().getEffect().is(ModSpellEffects.OVERWORLD_TETHER.getKey());
    }

}
