package com.dodsleystudio.runicodyssey.spell.sage_domain.size;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.EntityLookupUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class SizeTransitionTracker {

    public static final int TRANSITION_TICKS = 40; // 2 seconds

    private record TransitionKey(UUID entityId, ResourceLocation modifierId) {}

    private static final Map<TransitionKey, ScaleTransition> TRANSITIONS = new HashMap<>();

    static void begin(LivingEntity entity, ResourceLocation modifierId, Holder<Attribute> attribute, double targetValue) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;

        TransitionKey key = new TransitionKey(entity.getUUID(), modifierId);

        // Mid-transition the live modifier holds the current eased value, so retargeting continues from it.
        // It is left in place until the next tick rewrites it, so the entity never flickers to normal size.
        AttributeModifier existing = instance.getModifier(modifierId);
        double currentValue = existing != null ? existing.amount() : 0.0;

        if (existing == null && targetValue == 0.0) {
            TRANSITIONS.remove(key);
            return;
        }

        TRANSITIONS.put(key, new ScaleTransition(modifierId, attribute, currentValue, targetValue));
    }

    static void cancel(LivingEntity entity, ResourceLocation modifierId) {
        TRANSITIONS.remove(new TransitionKey(entity.getUUID(), modifierId));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (TRANSITIONS.isEmpty()) return;

        Iterator<Map.Entry<TransitionKey, ScaleTransition>> it = TRANSITIONS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<TransitionKey, ScaleTransition> entry = it.next();
            ScaleTransition transition = entry.getValue();

            LivingEntity entity = EntityLookupUtil.resolveLivingEntity(entry.getKey().entityId());
            if (entity == null) {
                it.remove();
                continue;
            }

            transition.ticksElapsed++;
            float progress = Math.min(1.0f, (float) transition.ticksElapsed / TRANSITION_TICKS);
            double currentValue = Mth.lerp(progress, transition.from, transition.to);

            AttributeInstance instance = entity.getAttribute(transition.attribute);
            if (instance != null) {
                if (currentValue != 0.0) {
                    // One in-place update per tick, so the entity never sees an intermediate removed state.
                    instance.addOrUpdateTransientModifier(new AttributeModifier(
                            transition.modifierId, currentValue, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
                    ));
                } else {
                    instance.removeModifier(transition.modifierId);
                }
            }

            if (transition.attribute.equals(Attributes.SCALE) && transition.to != 0.0
                    && entity.level() instanceof ServerLevel level) {
                drawHelix(level, entity);
            }

            if (progress >= 1.0f) {
                it.remove();
            }
        }
    }

    private static void drawHelix(ServerLevel level, LivingEntity entity) {
        CastVisualUtil.helixRising(level, entity, ParticleTypes.GLOW, 1.0f);
    }

    private static class ScaleTransition {
        final ResourceLocation modifierId;
        final Holder<Attribute> attribute;
        final double from;
        final double to;
        int ticksElapsed = 0;

        ScaleTransition(ResourceLocation modifierId, Holder<Attribute> attribute, double from, double to) {
            this.modifierId = modifierId;
            this.attribute = attribute;
            this.from = from;
            this.to = to;
        }
    }
}
