package com.dodsleystudio.doddercraft.spell.events;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.spell.ModEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = Doddercraft.MODID)
public class WindwalkingEvents {

    private static final ResourceLocation ENABLE_FLIGHT_RL =
            ResourceLocation.fromNamespaceAndPath(Doddercraft.MODID, "enable_flight");

    private static final AttributeModifier ENABLE_FLIGHT =
            new AttributeModifier(ENABLE_FLIGHT_RL, 1.0D, AttributeModifier.Operation.ADD_VALUE);

    @SubscribeEvent
    public static void onAdded(MobEffectEvent.Added event) {
        if (isNotWindwalkingEffect(event)) return;
        if (event.getEntity() instanceof ServerPlayer player) {
            enableFlight(player);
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
    public static void onExpired(MobEffectEvent.Expired event) {
        if (isNotWindwalkingEffect(event)) return;
        if (event.getEntity() instanceof ServerPlayer player) {
            disableFlight(player);
        }
    }

    @SubscribeEvent
    public static void onRemoved(MobEffectEvent.Remove event) {
        if (isNotWindwalkingEffect(event)) return;
        if (event.getEntity() instanceof ServerPlayer player) {
            disableFlight(player, false);
        }
    }

    private static boolean isNotWindwalkingEffect(MobEffectEvent event) {
        return event.getEffectInstance() == null || !event.getEffectInstance().getEffect().is(ModEffects.WINDWALKING.getKey());
    }

    private static void enableFlight(ServerPlayer player) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) return;

        flight.removeModifier(ENABLE_FLIGHT_RL);
        flight.addTransientModifier(ENABLE_FLIGHT);
    }

    private static void disableFlight(ServerPlayer player, boolean safely) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) return;

        flight.removeModifier(ENABLE_FLIGHT_RL);

        if (safely) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, 0, true, false, true));
        }
    }

    private static void disableFlight(ServerPlayer player) {
        disableFlight(player, true);
    }

    private static void resync(Player entity) {
        if (!(entity instanceof ServerPlayer player)) return;

        if (player.hasEffect(ModEffects.WINDWALKING)) {
            enableFlight(player);
        } else {
            disableFlight(player, false);
        }
    }
}
