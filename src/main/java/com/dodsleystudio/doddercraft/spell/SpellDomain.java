package com.dodsleystudio.doddercraft.spell;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public enum SpellDomain {
    SAGE("SAGE", ChatFormatting.GREEN, SoundEvents.EVOKER_CAST_SPELL),
    FLAME("FLAME", ChatFormatting.RED, SoundEvents.BLAZE_SHOOT),
    FROST("FROST", ChatFormatting.AQUA, SoundEvents.EVOKER_CAST_SPELL),
    STORM("STORM", ChatFormatting.BLUE, SoundEvents.EVOKER_CAST_SPELL),
    VOID("VOID", ChatFormatting.DARK_PURPLE, SoundEvents.PORTAL_TRAVEL),
    STONE("STONE", ChatFormatting.GRAY, SoundEvents.EVOKER_CAST_SPELL),
    SOUL("SOUL", ChatFormatting.DARK_AQUA, SoundEvents.EVOKER_CAST_SPELL);

    private final String label;
    private final ChatFormatting colour;
    private final SoundEvent castSound;

    SpellDomain(String label, ChatFormatting colour, SoundEvent castSound) {
        this.label = label;
        this.colour = colour;
        this.castSound = castSound;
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
