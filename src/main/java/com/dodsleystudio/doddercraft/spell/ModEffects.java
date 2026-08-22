package com.dodsleystudio.doddercraft.spell;

import com.dodsleystudio.doddercraft.spell.effects.AquamorphedEffect;
import com.dodsleystudio.doddercraft.spell.effects.FrozenEffect;
import com.dodsleystudio.doddercraft.spell.effects.OverworldTetherEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import com.dodsleystudio.doddercraft.spell.effects.LandsicknessEffect;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, "doddercraft");

    public static final DeferredHolder<MobEffect, MobEffect> OVERWORLD_TETHER =
            MOB_EFFECTS.register("overworld_tether", OverworldTetherEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> AQUAMORPHED =
            MOB_EFFECTS.register("aquamorphed", AquamorphedEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> LANDSICKNESS =
            MOB_EFFECTS.register("landsickness", LandsicknessEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> FROZEN =
            MOB_EFFECTS.register("frozen", FrozenEffect::new);

    public static void register(IEventBus modEventBus) {
        MOB_EFFECTS.register(modEventBus);
    }
}
