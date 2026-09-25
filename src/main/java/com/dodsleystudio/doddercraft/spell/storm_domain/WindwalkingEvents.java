package com.dodsleystudio.doddercraft.spell.storm_domain;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.spell.registry.ModSpellEffects;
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

    private static final float CREATIVE_FLYING_SPEED = 0.05F;

    @SubscribeEvent
    public static void onAdded(MobEffectEvent.Added event) {
        if (isNotWindwalkingEffect(event)) return;
        if (event.getEntity() instanceof ServerPlayer player) {
            enableFlight(player, event.getEffectInstance().getAmplifier());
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
        return event.getEffectInstance() == null || !event.getEffectInstance().getEffect().is(ModSpellEffects.WINDWALKING.getKey());
    }

    private static void enableFlight(ServerPlayer player, int amplifier) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) return;

        flight.removeModifier(ENABLE_FLIGHT_RL);
        flight.addTransientModifier(ENABLE_FLIGHT);

        float speed = getFlightSpeed(amplifier);
        player.getAbilities().setFlyingSpeed(speed);
        player.onUpdateAbilities();
    }

    private static void disableFlight(ServerPlayer player, boolean safely) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) return;

        flight.removeModifier(ENABLE_FLIGHT_RL);

        player.getAbilities().setFlyingSpeed(CREATIVE_FLYING_SPEED);
        player.onUpdateAbilities();

        if (safely) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, 0, true, false, true));
        }
    }

    private static void disableFlight(ServerPlayer player) {
        disableFlight(player, true);
    }

    private static void resync(Player entity) {
        if (!(entity instanceof ServerPlayer player)) return;

        MobEffectInstance instance = player.getEffect(ModSpellEffects.WINDWALKING);
        if (instance != null) {
            enableFlight(player, instance.getAmplifier());
        } else {
            disableFlight(player, false);
        }
    }

    private static float getFlightSpeed(int amplifier) {
        return switch (amplifier) {
            case 0 -> 0.01F; // A mere trundle, not effective for long distance travel
            case 1 -> 0.03F; // About regular walking speed
            case 2 -> CREATIVE_FLYING_SPEED;
            default -> CREATIVE_FLYING_SPEED;
        };
    }
}
