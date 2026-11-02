package com.dodsleystudio.runicodyssey.spell.core;

import com.dodsleystudio.runicodyssey.registry.ModSounds;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.StringRepresentable;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;

public enum SpellDomain implements StringRepresentable {
    SAGE("SAGE", ChatFormatting.GREEN, () -> SoundEvents.EVOKER_CAST_SPELL),
    STONE("STONE", ChatFormatting.GRAY, ModSounds.CAST_STONE),
    FROST("FROST", ChatFormatting.WHITE, () -> SoundEvents.BREEZE_IDLE_AIR),
    STORM("STORM", ChatFormatting.BLUE, () -> SoundEvents.BREEZE_DEATH),
    TIDE("TIDE", ChatFormatting.AQUA, () -> SoundEvents.CONDUIT_ACTIVATE),
    FLAME("FLAME", ChatFormatting.RED, () -> SoundEvents.BLAZE_SHOOT),
    VOID("VOID", ChatFormatting.DARK_PURPLE, () -> SoundEvents.ENDERMAN_TELEPORT),
    SCULK("SCULK", ChatFormatting.DARK_AQUA, () -> SoundEvents.SCULK_SHRIEKER_SHRIEK);

    private final String label;
    private final ChatFormatting colour;
    // A Supplier so SpellDomain can be loaded before registries are populated (ModSounds is resolved on use)
    private final Supplier<SoundEvent> castSound;

    public static final Codec<SpellDomain> CODEC =
            StringRepresentable.fromEnum(SpellDomain::values);

    public static final Codec<Set<SpellDomain>> SET_CODEC =
            CODEC.listOf().xmap(HashSet::new, List::copyOf);

    public static final StreamCodec<ByteBuf, SpellDomain> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(SpellDomain::valueOf, SpellDomain::name);

    SpellDomain(String label, ChatFormatting colour, Supplier<SoundEvent> castSound) {
        this.label = label;
        this.colour = colour;
        this.castSound = castSound;
    }

    @Override
    public String getSerializedName() {
        return label;
    }

    /** Lowercase id used in registry names and translation keys, e.g. "frost" */
    public String getId() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component getDisplayName() {
        return Component.literal(label).withStyle(colour);
    }

    public ChatFormatting getColor() {
        return colour;
    }

    public SoundEvent getCastSound() {
        return castSound.get();
    }
}
