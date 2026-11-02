package com.dodsleystudio.runicodyssey.spell.common.summon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.Optional;
import java.util.UUID;

public record SummonData(UUID ownerId, long expiresAt, Optional<UUID> hostileTarget) {
    public static final SummonData EMPTY = new SummonData(new UUID(0L, 0L), 0L, Optional.empty());

    public static final Codec<SummonData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("owner").forGetter(SummonData::ownerId),
            Codec.LONG.fieldOf("expires_at").forGetter(SummonData::expiresAt),
            UUIDUtil.CODEC.optionalFieldOf("hostile_target").forGetter(SummonData::hostileTarget)
    ).apply(instance, SummonData::new));

    public SummonData withoutHostileTarget() {
        return new SummonData(ownerId, expiresAt, Optional.empty());
    }
}
