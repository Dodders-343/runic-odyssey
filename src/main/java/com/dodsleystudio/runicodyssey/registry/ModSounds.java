package com.dodsleystudio.runicodyssey.registry;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, RunicOdyssey.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> CAST_FROST =
            SOUND_EVENTS.register("cast_frost",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "cast_frost")));

    public static final DeferredHolder<SoundEvent, SoundEvent> CAST_STONE =
            SOUND_EVENTS.register("cast_stone",
                    () -> SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "cast_stone")));

    public static void register(IEventBus modEventBus) {
        SOUND_EVENTS.register(modEventBus);
    }
}
