package com.dodsleystudio.runicodyssey.spell.sage_domain.size;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class SizeChangeEvents {

    @SubscribeEvent
    public static void onApplicable(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;

        boolean addingMinimorphed = SizeProfile.isMinimorphed(event.getEffectInstance());
        boolean addingMegamorphed = SizeProfile.isMegamorphed(event.getEffectInstance());

        boolean hasOpposite = (addingMinimorphed && entity.hasEffect(ModSpellEffects.MEGAMORPHED))
                || (addingMegamorphed && entity.hasEffect(ModSpellEffects.MINIMORPHED));

        if (hasOpposite) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            entity.removeEffect(ModSpellEffects.MINIMORPHED);
            entity.removeEffect(ModSpellEffects.MEGAMORPHED);
            SizeModifierUtil.clear(entity, true);
        }
    }

    @SubscribeEvent
    public static void onAdded(MobEffectEvent.Added event) {
        SizeProfile profile = SizeProfile.of(event.getEffectInstance());
        if (profile != null && event.getEntity() instanceof LivingEntity entity) {
            SizeModifierUtil.apply(entity, profile, true);
        }
    }

    @SubscribeEvent
    public static void onExpired(MobEffectEvent.Expired event) {
        if (SizeProfile.of(event.getEffectInstance()) != null && event.getEntity() instanceof LivingEntity entity) {
            SizeModifierUtil.clear(entity, true);
        }
    }

    @SubscribeEvent
    public static void onRemoved(MobEffectEvent.Remove event) {
        if (SizeProfile.of(event.getEffectInstance()) != null && event.getEntity() instanceof LivingEntity entity) {
            SizeModifierUtil.clear(entity, true);
        }
    }

    @SubscribeEvent
    public static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        SizeModifierUtil.resync(event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        SizeModifierUtil.resync(event.getEntity());
    }

    @SubscribeEvent
    public static void onPlaySound(PlayLevelSoundEvent.AtEntity event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;

        SizeProfile profile = SizeProfile.of(entity);
        if (profile == null) return;

        event.setNewPitch(event.getOriginalPitch() * profile.pitch());
        event.setNewVolume(event.getOriginalVolume() * profile.volume());
    }
}
