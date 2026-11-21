package com.dodsleystudio.runicodyssey.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Per-world settings, stored in the world's serverconfig folder and sent to players when they join */
public final class ModServerConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.DoubleValue ENGRAVING_XP_MULTIPLIER;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        ENGRAVING_XP_MULTIPLIER = builder
                .comment("Multiplies the XP cost of every Runic Engraving recipe, e.g. 0.5 halves it and 2.0 doubles it")
                .defineInRange("engravingXpMultiplier", 1.0, 0.1, 10.0);

        SPEC = builder.build();
    }

    private ModServerConfig() {}

    // Falls back to the default before a world's config has loaded, e.g. JEI drawing outside a world
    public static double engravingXpMultiplier() {
        return SPEC.isLoaded() ? ENGRAVING_XP_MULTIPLIER.get() : ENGRAVING_XP_MULTIPLIER.getDefault();
    }
}
