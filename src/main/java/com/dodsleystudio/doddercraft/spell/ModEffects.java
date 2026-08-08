package com.dodsleystudio.doddercraft.spell;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, "doddercraft");

    public static final DeferredHolder<MobEffect, MobEffect> OVERWORLD_TETHER =
            MOB_EFFECTS.register("overworld_tether",
                    () -> new MobEffect(MobEffectCategory.NEUTRAL, 0x800080) {});

    public static void register(IEventBus modEventBus) {
        MOB_EFFECTS.register(modEventBus);
    }
}
