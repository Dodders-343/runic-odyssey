package com.dodsleystudio.runicodyssey.spell.sage_domain.size;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

import java.util.List;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class MinimorphedEvents {

    private static final List<ResourceKey<GameEvent>> QUIET_EVENTS =
            List.of(GameEvent.STEP.key(), GameEvent.HIT_GROUND.key(), GameEvent.SWIM.key());

    // === Stealth ===

    @SubscribeEvent
    public static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
        SizeProfile profile = SizeProfile.of(event.getEntity());
        if (profile == null) return;

        event.modifyVisibility(profile.visibility());
    }

    @SubscribeEvent
    public static void onGameEvent(VanillaGameEvent event) {
        if (!(event.getCause() instanceof LivingEntity entity)) return;

        SizeProfile profile = SizeProfile.of(entity);
        if (profile == null || !profile.quietSteps()) return;

        if (QUIET_EVENTS.stream().anyMatch(quiet -> event.getVanillaEvent().is(quiet))) {
            event.setCanceled(true);
        }
    }

    // === Combat ===

    // Knockback is scaled by 1 + the profile's knockback, so -0.5 halves it. The event doesn't say who hit, so the
    // attacker is whoever hurt the target this tick; vanilla records them just before applying the knockback.
    @SubscribeEvent
    public static void onKnockBack(LivingKnockBackEvent event) {
        LivingEntity target = event.getEntity();
        LivingEntity attacker = target.getLastHurtByMob();
        if (attacker == null || target.getLastHurtByMobTimestamp() != target.tickCount) return;

        SizeProfile profile = SizeProfile.of(attacker.getEffect(ModSpellEffects.MINIMORPHED));
        if (profile == null) return;

        event.setStrength(event.getStrength() * (float) Math.max(0.0, 1.0 + profile.knockback()));
    }
}
