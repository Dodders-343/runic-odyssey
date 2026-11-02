package com.dodsleystudio.runicodyssey.advancements;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModCriteriaTriggers {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, RunicOdyssey.MODID);

    // One per domain, registered as e.g. runic_odyssey:sage_knowledge_gained
    private static final Map<SpellDomain, Supplier<DomainKnowledgeGainedTrigger>> DOMAIN_KNOWLEDGE_GAINED =
            new EnumMap<>(SpellDomain.class);

    static {
        for (SpellDomain domain : SpellDomain.values()) {
            String name = domain.getId() + "_knowledge_gained";
            DOMAIN_KNOWLEDGE_GAINED.put(domain, TRIGGERS.register(name, DomainKnowledgeGainedTrigger::new));
        }
    }

    public static DomainKnowledgeGainedTrigger domainKnowledgeGained(SpellDomain domain) {
        return DOMAIN_KNOWLEDGE_GAINED.get(domain).get();
    }

    public static void register(IEventBus modEventBus) {
        TRIGGERS.register(modEventBus);
    }
}
