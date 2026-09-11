package com.dodsleystudio.doddercraft.advancements;

import com.dodsleystudio.doddercraft.Doddercraft;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCriteriaTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, Doddercraft.MODID);

    public static final Supplier<SageKnowledgeGainedTrigger> SAGE_KNOWLEDGE_GAINED =
            TRIGGERS.register("sage_knowledge_gained", SageKnowledgeGainedTrigger::new);

    public static final Supplier<FlameKnowledgeGainedTrigger> FLAME_KNOWLEDGE_GAINED =
            TRIGGERS.register("flame_knowledge_gained", FlameKnowledgeGainedTrigger::new);

    public static final Supplier<FrostKnowledgeGainedTrigger> FROST_KNOWLEDGE_GAINED =
            TRIGGERS.register("frost_knowledge_gained", FrostKnowledgeGainedTrigger::new);

    public static final Supplier<StormKnowledgeGainedTrigger> STORM_KNOWLEDGE_GAINED =
            TRIGGERS.register("storm_knowledge_gained", StormKnowledgeGainedTrigger::new);

    public static final Supplier<StoneKnowledgeGainedTrigger> STONE_KNOWLEDGE_GAINED =
            TRIGGERS.register("stone_knowledge_gained", StoneKnowledgeGainedTrigger::new);

    public static final Supplier<TideKnowledgeGainedTrigger> TIDE_KNOWLEDGE_GAINED =
            TRIGGERS.register("tide_knowledge_gained", TideKnowledgeGainedTrigger::new);

    public static final Supplier<VoidKnowledgeGainedTrigger> VOID_KNOWLEDGE_GAINED =
            TRIGGERS.register("void_knowledge_gained", VoidKnowledgeGainedTrigger::new);

    public static final Supplier<SculkKnowledgeGainedTrigger> SCULK_KNOWLEDGE_GAINED =
            TRIGGERS.register("sculk_knowledge_gained", SculkKnowledgeGainedTrigger::new);

    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}