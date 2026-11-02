package com.dodsleystudio.runicodyssey.spell.sage_domain.unlocks;

import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** How Meditation unlocks one spell domain */
public interface DomainUnlock {
    SpellDomain domain();

    /** Whether Meditation should attempt this unlock. Only asked while the domain is still unknown. */
    boolean isAttemptable(ServerLevel level, ServerPlayer player);

    /** Gathers inward around the player while Meditation charges towards this unlock */
    ParticleOptions chargeParticle();

    default void onChargeTick(ServerLevel level, ServerPlayer player) {
        // no-op by default - only unlocks with a mid-cast effect override this
    }

    void unlock(ServerLevel level, ServerPlayer player);
}
