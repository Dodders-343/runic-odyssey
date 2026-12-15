package com.dodsleystudio.runicodyssey.spell.core;

import com.dodsleystudio.runicodyssey.spell.registry.ModSpells;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;

import java.util.List;

public interface Spell {
    void cast(ServerLevel level, Player player, int power);

    default void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        // no-op by default - only spells that support targeting another entity override this
        cast(level, caster, power);
    }

    default void castAtTarget(ServerLevel level, Player caster, SpellTarget target, int power) {
        // no-op by default - only spells that use ray targeting override this
        cast(level, caster, power);
    }

    default void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        // no-op by default - only spells that have a mid-cast effect override this
    }

    default boolean canCastIn(ServerLevel level) {
        // no-op by default - only spells that support restrictions on casting based on dimension override this
        return true;
    }

    @Nullable
    default Component getCastBlockedReason(Player caster, @Nullable LivingEntity target) {
        // null by default - only spells that can't be cast by or on certain entities override this
        return null;
    }

    // For spells whose answer depends on the point aimed at, which the version above can't see. The point is null
    // unless the spell is ray targeted. Whether it's the sneak variant is in SpellCastState.
    @Nullable
    default Component getCastBlockedReason(Player caster, @Nullable LivingEntity target, @Nullable SpellTarget point) {
        return getCastBlockedReason(caster, target);
    }

    default SpellCastMode getPrimaryCastMode() {
        return SpellCastMode.SELF;
    }

    default SpellCastMode getShiftCastMode() {
        return getPrimaryCastMode();
    }

    // Whether a ray-targeted spell can land on a living entity. Spells that only want the block the player is looking
    // at override this to let the ray pass through entities.
    default boolean rayHitsEntities() {
        return true;
    }

    int getCost(int power);

    int getCooldown(int power);

    int getCastingTime(int power);

    default SoundEvent getCastSound() { return getDomain().getCastSound(); }

    default double getTargetingRange(int power) { return 0.0D; }

    default float getCastingProgress(int power, int remainingUseDuration) {
        int castingTime = getCastingTime(power);
        float progress = 1.0F - ((float) remainingUseDuration / castingTime);
        return Mth.clamp(progress, 0.0F, 1.0F);
    }

    default Component getDisplayName() {
        // e.g. runic_odyssey:fireball -> spell.runic_odyssey.fireball_spell
        ResourceLocation id = ModSpells.getId(this);
        return Component.translatable("spell." + id.getNamespace() + "." + id.getPath() + "_spell")
                .withStyle(getDomain().getColor());
    }

    default Component getDescription() {
        ResourceLocation id = ModSpells.getId(this);
        return Component.translatable("spell." + id.getNamespace() + "." + id.getPath() + "_spell.description");
    }

    // Numbers shown in tooltips, e.g. radius or duration.
    default List<SpellStat> getStats() {
        return List.of();
    }

    // Extra lines shown under the stats for the given power range, e.g. limits on where the spell works
    default List<Component> getNotes(int minPower, int maxPower) {
        return List.of();
    }

    SpellDomain getDomain();
}