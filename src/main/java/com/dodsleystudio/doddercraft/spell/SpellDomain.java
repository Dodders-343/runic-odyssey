package com.dodsleystudio.doddercraft.spell;

import com.dodsleystudio.doddercraft.ModSounds;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.StringRepresentable;

import java.util.List;
import java.util.Set;

public enum SpellDomain implements StringRepresentable {
    SAGE("SAGE", ChatFormatting.GREEN, SoundEvents.EVOKER_CAST_SPELL),
    FLAME("FLAME", ChatFormatting.RED, SoundEvents.BLAZE_SHOOT),
    FROST("FROST", ChatFormatting.WHITE, ModSounds.CAST_FROST.get()),
    STORM("STORM", ChatFormatting.BLUE, SoundEvents.BREEZE_DEATH),
    VOID("VOID", ChatFormatting.DARK_PURPLE, SoundEvents.ENDERMAN_TELEPORT),
    TIDE("TIDE", ChatFormatting.AQUA, SoundEvents.CONDUIT_ACTIVATE),
    STONE("STONE", ChatFormatting.GRAY, ModSounds.CAST_STONE.get()),
    SCULK("SCULK", ChatFormatting.DARK_AQUA, SoundEvents.SCULK_SHRIEKER_SHRIEK);

    private final String label;
    private final ChatFormatting colour;
    private final SoundEvent castSound;

    public static final Codec<SpellDomain> CODEC =
            StringRepresentable.fromEnum(SpellDomain::values);
    public static final Codec<Set<SpellDomain>> SET_CODEC =
            CODEC.listOf().xmap(Set::copyOf, List::copyOf);
    public static final StreamCodec<ByteBuf, SpellDomain> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.map(SpellDomain::valueOf, SpellDomain::name);

    SpellDomain(String label, ChatFormatting colour, SoundEvent castSound) {
        this.label = label;
        this.colour = colour;
        this.castSound = castSound;
    }

    @Override
    public String getSerializedName() {
        return label;
    }

    public Component getDisplayName() {
        return Component.literal(label).withStyle(colour);
    }

    public ChatFormatting getColor() {
        return colour;
    }

    public SoundEvent getCastSound() {
        return castSound;
    }
}
