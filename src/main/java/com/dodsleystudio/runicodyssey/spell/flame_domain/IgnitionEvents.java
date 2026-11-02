package com.dodsleystudio.runicodyssey.spell.flame_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class IgnitionEvents {

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (!source.is(DamageTypes.ON_FIRE) && !source.is(DamageTypes.IN_FIRE)) return;

        LivingEntity entity = event.getEntity();
        Player owner = FlameDomainUtil.getIgnitionOwner(entity);
        if (owner != null) {
            entity.setLastHurtByPlayer(owner);
        }
    }
}
