package com.dodsleystudio.runicodyssey.spell.storm_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import javax.annotation.Nullable;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class WindwalkingEvents {

    private static final ResourceLocation ENABLE_FLIGHT_RL =
            ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "enable_flight");

    private static final AttributeModifier ENABLE_FLIGHT =
            new AttributeModifier(ENABLE_FLIGHT_RL, 1.0D, AttributeModifier.Operation.ADD_VALUE);

    private static final float CREATIVE_FLYING_SPEED = 0.05F;

    @SubscribeEvent
    public static void onAdded(MobEffectEvent.Added event) {
        if (!affectsFlight(event)) return;
        if (event.getEntity() instanceof ServerPlayer player) {
            updateFlight(player, event.getEffectInstance(), null, true, true);
        }
    }

    @SubscribeEvent
    public static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            updateFlight(player, null, null, false, false);
        }
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            updateFlight(player, null, null, false, false);
        }
    }

    @SubscribeEvent
    public static void onExpired(MobEffectEvent.Expired event) {
        if (!affectsFlight(event)) return;
        if (event.getEntity() instanceof ServerPlayer player) {
            updateFlight(player, null, event.getEffectInstance().getEffect(), true, false);
        }
    }

    @SubscribeEvent
    public static void onRemoved(MobEffectEvent.Remove event) {
        if (!affectsFlight(event)) return;
        if (event.getEntity() instanceof ServerPlayer player) {
            updateFlight(player, null, event.getEffectInstance().getEffect(), false, false);
        }
    }

    private static boolean affectsFlight(MobEffectEvent event) {
        MobEffectInstance instance = event.getEffectInstance();
        if (instance == null) return false;

        return instance.getEffect().is(ModSpellEffects.WINDWALKING.getKey())
                || instance.getEffect().is(ModSpellEffects.MEGAMORPHED.getKey())
                || instance.getEffect().is(ModSpellEffects.MINIMORPHED.getKey());
    }

    private static void updateFlight(ServerPlayer player, @Nullable MobEffectInstance adding,
                                     @Nullable Holder<MobEffect> ending, boolean safely, boolean notify) {
        MobEffectInstance windwalking = activeEffect(player, ModSpellEffects.WINDWALKING, adding, ending);
        boolean megamorphed = activeEffect(player, ModSpellEffects.MEGAMORPHED, adding, ending) != null;
        boolean minimorphed = activeEffect(player, ModSpellEffects.MINIMORPHED, adding, ending) != null;

        if (windwalking != null && !megamorphed) {
            enableFlight(player, minimorphed ? CREATIVE_FLYING_SPEED : getFlightSpeed(windwalking.getAmplifier()));
            return;
        }

        disableFlight(player, safely);

        if (notify && windwalking != null) {
            player.displayClientMessage(Component.translatable("message.runic_odyssey.too_heavy_to_fly"), true);
        }
    }

    @Nullable
    private static MobEffectInstance activeEffect(ServerPlayer player, Holder<MobEffect> effect,
                                                  @Nullable MobEffectInstance adding, @Nullable Holder<MobEffect> ending) {
        MobEffectInstance existing = player.getEffect(effect);

        if (adding != null && adding.getEffect().is(effect.unwrapKey().orElseThrow())) {
            // A weaker re-application doesn't replace a stronger running effect, so keep the stronger one.
            return existing != null && existing.getAmplifier() > adding.getAmplifier() ? existing : adding;
        }

        if (ending != null && ending.is(effect.unwrapKey().orElseThrow())) return null;
        return existing;
    }

    private static void enableFlight(ServerPlayer player, float speed) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) return;

        flight.removeModifier(ENABLE_FLIGHT_RL);
        flight.addTransientModifier(ENABLE_FLIGHT);

        player.getAbilities().setFlyingSpeed(speed);
        player.onUpdateAbilities();
    }

    private static void disableFlight(ServerPlayer player, boolean safely) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null) return;

        boolean hadFlight = flight.getModifier(ENABLE_FLIGHT_RL) != null;
        flight.removeModifier(ENABLE_FLIGHT_RL);

        player.getAbilities().setFlyingSpeed(CREATIVE_FLYING_SPEED);
        player.onUpdateAbilities();

        if (safely && hadFlight) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 400, 0, true, false, true));
        }
    }

    public static float flightSpeed(Player player) {
        MobEffectInstance windwalking = player.getEffect(ModSpellEffects.WINDWALKING);
        if (windwalking == null || player.hasEffect(ModSpellEffects.MINIMORPHED)) return CREATIVE_FLYING_SPEED;

        return getFlightSpeed(windwalking.getAmplifier());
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
