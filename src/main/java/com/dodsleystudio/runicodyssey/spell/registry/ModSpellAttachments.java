package com.dodsleystudio.runicodyssey.spell.registry;

import com.dodsleystudio.runicodyssey.RunicOdyssey;

import com.dodsleystudio.runicodyssey.spell.common.summon.SummonData;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpiritualData;
import com.dodsleystudio.runicodyssey.spell.sculk_domain.EssenceData;
import com.dodsleystudio.runicodyssey.spell.void_domain.ReturnLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class ModSpellAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, RunicOdyssey.MODID);

    public static final Supplier<AttachmentType<Set<SpellDomain>>> KNOWN_DOMAINS =
            ATTACHMENT_TYPES.register("known_domains",
                    () -> AttachmentType.builder((Supplier<Set<SpellDomain>>) HashSet::new)
                            .serialize(SpellDomain.SET_CODEC)
                            .copyOnDeath()
                            .build());

    public static final DeferredHolder<AttachmentType<?>,AttachmentType<ReturnLocation>> RETURN_LOCATION =
            ATTACHMENT_TYPES.register("return_location",
                    () -> AttachmentType.builder(() -> ReturnLocation.EMPTY).build());

    public static final Supplier<AttachmentType<SpiritualData>> SPIRITUAL_DATA =
            ATTACHMENT_TYPES.register("spiritual_data",
                    () -> AttachmentType.builder(SpiritualData::new)
                            .serialize(SpiritualData.CODEC)
                            .copyOnDeath()
                            .build()
            );

    public static final Supplier<AttachmentType<EssenceData>> ESSENCE_DATA =
            ATTACHMENT_TYPES.register(
                    "essence_data",
                    () -> AttachmentType.builder(() -> new EssenceData())
                            .serialize(EssenceData.CODEC)
                            .copyOnDeath()
                            .build()
            );

    public static final Supplier<AttachmentType<SummonData>> SUMMON_DATA =
            ATTACHMENT_TYPES.register("summon_data",
                    () -> AttachmentType.builder(() -> SummonData.EMPTY)
                            .serialize(SummonData.CODEC)
                            .build());

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    public static void addKnownDomain(ServerPlayer player, SpellDomain domain) {
        Set<SpellDomain> current = new HashSet<>(player.getData(KNOWN_DOMAINS.get()));
        current.add(domain);
        player.setData(KNOWN_DOMAINS.get(), current);
    }

    public static boolean hasKnownDomain(ServerPlayer player, SpellDomain domain) {
        return player.getData(KNOWN_DOMAINS.get()).contains(domain);
    }

    public static int countKnownDomains(ServerPlayer player) {
        return player.getData(KNOWN_DOMAINS.get()).size();
    }
}
