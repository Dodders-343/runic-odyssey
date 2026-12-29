package com.dodsleystudio.runicodyssey.spell.stone_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Vanilla fangs always do the same damage, so the fangs from the Fangs spell carry their own. Your own pets and
 * summons are not spared, which is a risk of casting this, but whatever you're riding is.
 */
@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class FangsEvents {
    private static final String DAMAGE_KEY = RunicOdyssey.MODID + ":fangs_damage";

    static void setDamage(EvokerFangs fangs, float damage) {
        fangs.getPersistentData().putFloat(DAMAGE_KEY, damage);
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        Entity fangs = event.getSource().getDirectEntity();
        if (!(fangs instanceof EvokerFangs) || !fangs.getPersistentData().contains(DAMAGE_KEY)) return;

        Entity caster = event.getSource().getEntity();
        if (caster != null && caster.getVehicle() == event.getEntity()) {
            event.setCanceled(true);
            return;
        }

        event.setAmount(fangs.getPersistentData().getFloat(DAMAGE_KEY));
    }
}
