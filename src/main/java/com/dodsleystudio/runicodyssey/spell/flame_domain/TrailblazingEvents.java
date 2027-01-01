package com.dodsleystudio.runicodyssey.spell.flame_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class TrailblazingEvents {
    private static final float EXHAUSTION_PER_TICK = 0.005F;
    // On top of sprinting: about a hunger point every 4 seconds at level II, every 10 at level III
    private static final float WATER_EXHAUSTION_PER_TICK = 0.05F;
    private static final float MASTERED_WATER_EXHAUSTION_PER_TICK = 0.02F;

    private static final int SPRINT_SOUND_INTERVAL_TICKS = 10;
    private static final float SPRINT_SOUND_VOLUME = 0.6F;

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity) || !(entity.level() instanceof ServerLevel level)) return;

        MobEffectInstance trailblazing = entity.getEffect(ModSpellEffects.TRAILBLAZING);
        if (trailblazing == null || entity.isPassenger()) return;

        boolean ridden = entity.getControllingPassenger() instanceof Player;
        TrailblazingEffect.setMountSpeed(entity, ridden, trailblazing.getAmplifier());
        TrailblazingEffect.setSprintBoost(entity, entity.isSprinting() && !ridden, trailblazing.getAmplifier());
        if (entity.isSprinting()) {
            TrailblazingTracker.flareAhead(level, entity);
        }
        // Only players can be relied on to sprint; a mount or other creature trails whenever it moves
        if (entity.isSprinting() || !(entity instanceof Player)) {
            TrailblazingTracker.follow(level, entity);
        }

        if (entity instanceof Player player) {
            // Not while flying: a Jet Jump has its own sound
            if (player.isSprinting() && !player.getAbilities().flying
                    && player.tickCount % SPRINT_SOUND_INTERVAL_TICKS == 0) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_BURN,
                        SoundSource.PLAYERS, SPRINT_SOUND_VOLUME, SoundShapeUtil.randomPitch(level));
            }
            player.causeFoodExhaustion(EXHAUSTION_PER_TICK);
            if (TrailblazingEffect.isRunningOnWater(player)) {
                player.causeFoodExhaustion(trailblazing.getAmplifier() > 1
                        ? MASTERED_WATER_EXHAUSTION_PER_TICK : WATER_EXHAUSTION_PER_TICK);
            }
        }
    }

    @SubscribeEvent
    public static void onSprintStart(EntityTickEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer player && player.hasEffect(ModSpellEffects.TRAILBLAZING)
                && player.isSprinting() && !TrailblazingEffect.isSprintBoosted(player)) {
            TrailblazingEffect.warnIfTooHeavy(player);
        }
    }
}
