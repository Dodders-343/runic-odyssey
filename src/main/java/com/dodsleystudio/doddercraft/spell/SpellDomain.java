package com.dodsleystudio.doddercraft.spell;

import com.dodsleystudio.doddercraft.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public enum SpellDomain {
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
