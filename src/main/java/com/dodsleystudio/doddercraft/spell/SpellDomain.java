package com.dodsleystudio.doddercraft.spell;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public enum SpellDomain {
    SAGE("SAGE", ChatFormatting.GREEN, SoundEvents.EVOKER_CAST_SPELL),
    FLAME("FLAME", ChatFormatting.RED, SoundEvents.BLAZE_SHOOT),
    FROST("FROST", ChatFormatting.WHITE, SoundEvents.PLAYER_HURT_FREEZE),
    STORM("STORM", ChatFormatting.BLUE, SoundEvents.EVOKER_CAST_SPELL),
    VOID("VOID", ChatFormatting.DARK_PURPLE, SoundEvents.EVOKER_CAST_SPELL),
    TIDE("TIDE", ChatFormatting.AQUA, SoundEvents.CONDUIT_ACTIVATE),
    STONE("STONE", ChatFormatting.GRAY, SoundEvents.EVOKER_CAST_SPELL),
    SOUL("SOUL", ChatFormatting.DARK_GREEN, SoundEvents.EVOKER_CAST_SPELL);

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
