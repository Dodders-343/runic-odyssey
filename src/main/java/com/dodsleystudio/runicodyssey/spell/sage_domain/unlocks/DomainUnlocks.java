package com.dodsleystudio.runicodyssey.spell.sage_domain.unlocks;

import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellAttachments;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** The order Meditation attempts and hints at domain unlocks, plus Meditation's own sound */
public final class DomainUnlocks {

    private static final List<DomainUnlock> ATTEMPT_ORDER = attemptOrder();

    // Sage is never hinted, and Sculk is only hinted once it's the last domain left
    private static final List<SpellDomain> HINT_ORDER = Arrays.stream(SpellDomain.values())
            .filter(domain -> domain != SpellDomain.SAGE && domain != SpellDomain.SCULK)
            .toList();

    /** Played when Sage is unlocked, or when a cast unlocks nothing */
    public static final SoundEvent DEFAULT_SOUND = SoundEvents.EVOKER_CAST_SPELL;

    private DomainUnlocks() {}

    // SpellDomain's declaration order, except that Sculk is tried just before Stone if both could unlock at once
    private static List<DomainUnlock> attemptOrder() {
        Map<SpellDomain, DomainUnlock> unlocks = new EnumMap<>(SpellDomain.class);
        for (DomainUnlock unlock : List.of(
                new SageUnlock(), new StoneUnlock(), new FrostUnlock(), new StormUnlock(),
                new TideUnlock(), new FlameUnlock(), new VoidUnlock(), new SculkUnlock())) {
            unlocks.put(unlock.domain(), unlock);
        }

        List<DomainUnlock> order = new ArrayList<>();
        for (SpellDomain domain : SpellDomain.values()) {
            if (domain == SpellDomain.SCULK) continue;
            if (domain == SpellDomain.STONE) order.add(unlocks.get(SpellDomain.SCULK));
            order.add(unlocks.get(domain));
        }
        return List.copyOf(order);
    }

    public static @Nullable DomainUnlock findAttemptable(ServerLevel level, ServerPlayer player) {
        for (DomainUnlock unlock : ATTEMPT_ORDER) {
            if (ModSpellAttachments.hasKnownDomain(player, unlock.domain())) continue;

            if (unlock.isAttemptable(level, player)) {
                return unlock;
            }
        }
        return null;
    }

    public static void playDefaultSound(ServerLevel level, ServerPlayer player) {
        float pitch = SoundShapeUtil.randomPitch(level);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                DEFAULT_SOUND, SoundSource.PLAYERS, 0.75F, pitch);
    }

    public static void sendHint(ServerPlayer player) {
        int domainCount = ModSpellAttachments.countKnownDomains(player);
        int totalDomains = SpellDomain.values().length;

        if (domainCount >= totalDomains) {
            player.displayClientMessage(Component.translatable("message.runic_odyssey.all_domains_unlocked"), false);
            return;
        }

        for (SpellDomain domain : HINT_ORDER) {
            if (!ModSpellAttachments.hasKnownDomain(player, domain)) {
                sendHint(player, domain);
                return;
            }
        }

        if (domainCount == totalDomains - 1 && !ModSpellAttachments.hasKnownDomain(player, SpellDomain.SCULK)) {
            sendHint(player, SpellDomain.SCULK);
        }
    }

    private static void sendHint(ServerPlayer player, SpellDomain domain) {
        player.displayClientMessage(
                Component.translatable("advancement.runic_odyssey.unlock_" + domain.getId() + "_domain.description").withStyle(domain.getColor()),
                false
        );
    }
}
