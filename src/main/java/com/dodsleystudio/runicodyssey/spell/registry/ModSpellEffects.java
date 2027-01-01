package com.dodsleystudio.runicodyssey.spell.registry;

import com.dodsleystudio.runicodyssey.RunicOdyssey;

import com.dodsleystudio.runicodyssey.spell.flame_domain.LavaBubbleEffect;
import com.dodsleystudio.runicodyssey.spell.flame_domain.TrailblazingEffect;
import com.dodsleystudio.runicodyssey.spell.frost_domain.FrozenEffect;
import com.dodsleystudio.runicodyssey.spell.sage_domain.MegamorphedEffect;
import com.dodsleystudio.runicodyssey.spell.sage_domain.MinimorphedEffect;
import com.dodsleystudio.runicodyssey.spell.storm_domain.WindwalkingEffect;
import com.dodsleystudio.runicodyssey.spell.tide_domain.AquamorphedEffect;
import com.dodsleystudio.runicodyssey.spell.tide_domain.LandsicknessEffect;
import com.dodsleystudio.runicodyssey.spell.tide_domain.WaterBubbleEffect;
import com.dodsleystudio.runicodyssey.spell.void_domain.OverworldTetherEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSpellEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, RunicOdyssey.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> OVERWORLD_TETHER =
            MOB_EFFECTS.register("overworld_tether", OverworldTetherEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> AQUAMORPHED =
            MOB_EFFECTS.register("aquamorphed", AquamorphedEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> LANDSICKNESS =
            MOB_EFFECTS.register("landsickness", LandsicknessEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> FROZEN =
            MOB_EFFECTS.register("frozen", FrozenEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> WINDWALKING =
            MOB_EFFECTS.register("windwalking", WindwalkingEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> WATER_BUBBLE =
            MOB_EFFECTS.register("water_bubble", WaterBubbleEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> LAVA_BUBBLE =
            MOB_EFFECTS.register("lava_bubble", LavaBubbleEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> MINIMORPHED =
            MOB_EFFECTS.register("minimorphed", MinimorphedEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> MEGAMORPHED =
            MOB_EFFECTS.register("megamorphed", MegamorphedEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> TRAILBLAZING =
            MOB_EFFECTS.register("trailblazing", TrailblazingEffect::new);

    public static void register(IEventBus modEventBus) {
        MOB_EFFECTS.register(modEventBus);
    }
}
