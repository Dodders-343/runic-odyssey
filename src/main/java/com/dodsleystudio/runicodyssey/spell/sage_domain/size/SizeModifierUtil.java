package com.dodsleystudio.runicodyssey.spell.sage_domain.size;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;
import java.util.function.ToDoubleFunction;

public final class SizeModifierUtil {

    private record Scaled(Holder<Attribute> attribute, ResourceLocation id, ToDoubleFunction<SizeProfile> value) {}

    private static final List<Scaled> SCALED = List.of(
            new Scaled(Attributes.SCALE, id("size_scale"), SizeProfile::scale),
            new Scaled(Attributes.MOVEMENT_SPEED, id("size_speed"), SizeProfile::speed),
            new Scaled(Attributes.BLOCK_INTERACTION_RANGE, id("size_block_reach"), SizeProfile::reach),
            new Scaled(Attributes.ENTITY_INTERACTION_RANGE, id("size_entity_reach"), SizeProfile::reach),
            new Scaled(Attributes.ATTACK_DAMAGE, id("size_attack_damage"), SizeProfile::attackDamage),
            new Scaled(Attributes.GRAVITY, id("size_gravity"), SizeProfile::gravity),
            new Scaled(Attributes.JUMP_STRENGTH, id("size_jump"), SizeProfile::jump),
            new Scaled(Attributes.FALL_DAMAGE_MULTIPLIER, id("size_fall_damage"), SizeProfile::fallDamage)
    );

    private record Flat(Holder<Attribute> attribute, ResourceLocation id, ToDoubleFunction<SizeProfile> value) {}

    private static final List<Flat> FLAT = List.of(
            // Only Megamorph's bonus: Minimorph's negative knockback is a multiplier, applied in MinimorphedEvents
            new Flat(Attributes.ATTACK_KNOCKBACK, id("size_attack_knockback"), profile -> Math.max(0.0, profile.knockback())),
            new Flat(Attributes.STEP_HEIGHT, id("size_step_height"), SizeProfile::stepBonus)
    );

    private SizeModifierUtil() {}

    public static void apply(LivingEntity entity, SizeProfile profile, boolean animate) {
        for (Scaled scaled : SCALED) {
            setScaled(entity, scaled, scaled.value().applyAsDouble(profile), animate);
        }
        for (Flat flat : FLAT) {
            setFlat(entity, flat, flat.value().applyAsDouble(profile));
        }
    }

    public static void clear(LivingEntity entity, boolean animate) {
        for (Scaled scaled : SCALED) {
            setScaled(entity, scaled, 0.0, animate);
        }
        for (Flat flat : FLAT) {
            setFlat(entity, flat, 0.0);
        }
    }

    public static void resync(LivingEntity entity) {
        if (entity == null) return;

        SizeProfile profile = SizeProfile.of(entity);
        if (profile != null) {
            apply(entity, profile, false);
        } else {
            clear(entity, false);
        }
    }

    private static void setScaled(LivingEntity entity, Scaled scaled, double value, boolean animate) {
        if (animate) {
            SizeTransitionTracker.begin(entity, scaled.id(), scaled.attribute(), value);
            return;
        }

        // Snapping must cancel any running transition, or it would overwrite this on the next tick.
        SizeTransitionTracker.cancel(entity, scaled.id());
        AttributeInstance instance = entity.getAttribute(scaled.attribute());
        if (instance == null) return;

        instance.removeModifier(scaled.id());
        if (value != 0.0) {
            instance.addTransientModifier(new AttributeModifier(
                    scaled.id(), value, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            ));
        }
    }

    private static void setFlat(LivingEntity entity, Flat flat, double value) {
        AttributeInstance instance = entity.getAttribute(flat.attribute());
        if (instance == null) return;

        instance.removeModifier(flat.id());
        if (value != 0.0) {
            instance.addTransientModifier(new AttributeModifier(
                    flat.id(), value, AttributeModifier.Operation.ADD_VALUE
            ));
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, path);
    }
}
