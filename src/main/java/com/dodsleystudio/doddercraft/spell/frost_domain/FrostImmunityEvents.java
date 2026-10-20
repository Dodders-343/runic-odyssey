package com.dodsleystudio.doddercraft.spell.frost_domain;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.spell.registry.ModSpellEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Doddercraft.MODID)
public class FrostImmunityEvents {

    @SubscribeEvent
    public static void onApplicable(MobEffectEvent.Applicable event) {
        if (!event.getEffectInstance().getEffect().is(ModSpellEffects.FROZEN.getKey())) return;

        if (event.getEntity() instanceof LivingEntity entity && FrostDomainUtil.isFreezeImmune(entity)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    // Vanilla sources such as powder snow add frozen ticks on their own, so they are wiped every tick
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()) return;

        if (event.getEntity().getTicksFrozen() > 0 && FrostDomainUtil.isFreezeImmune(event.getEntity())) {
            event.getEntity().setTicksFrozen(0);
        }
    }
}
