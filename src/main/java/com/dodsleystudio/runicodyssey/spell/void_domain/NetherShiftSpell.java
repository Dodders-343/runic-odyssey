package com.dodsleystudio.runicodyssey.spell.void_domain;

import com.dodsleystudio.runicodyssey.spell.common.SafeSpotUtil;
import com.dodsleystudio.runicodyssey.network.PortalWobblePacket;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.core.Spell;
import com.dodsleystudio.runicodyssey.spell.core.SpellCastMode;
import com.dodsleystudio.runicodyssey.spell.core.SpellDomain;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat;
import com.dodsleystudio.runicodyssey.spell.core.SpellStat.Unit;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;

import java.util.List;

public class NetherShiftSpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 200;
    private static final int CASTING_TIME = 60;
    private static final double RANGE = 5;
    private static final int BASE_TETHER_DURATION = 1200;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        handleShift(level, player, player, power);
    }

    @Override
    public void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        handleShift(level, caster, target, power);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        LivingEntity affected = target != null ? target : caster;

        if (!affected.isAlive()) { return; }

        float progress = getCastingProgress(power, remainingUseDuration);

        Vec3 center = affected.position();
        Vec3 body = CastVisualUtil.pointOnBody(affected, 0.5D);

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.PORTAL_AMBIENT, center, elapsedTicks, progress, 10);

        // === Growing portal particles ===
        int particleCount = 5 + (int) (progress * 30);
        CastVisualUtil.burst(level, body, affected, ParticleTypes.PORTAL, particleCount, 0.3D, 0.3D, 0.3D, 0.05D);

        // === Growing portal helix ===
        CastVisualUtil.helixRising(level, affected, ParticleTypes.REVERSE_PORTAL, progress, 0.25D);

        // === Screen wobble ===
        if (affected instanceof ServerPlayer affectedPlayer) {
            float intensity = progress * progress;
            PacketDistributor.sendToPlayer(affectedPlayer, new PortalWobblePacket(intensity));
            affected.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 10, 0, true, false, false));
        }

        // === Final 20%: increasingly intense portal effect ===
        if (progress > 0.8F) {
            // 0.0 at 80% -> 1.0 at 100%
            float finalProgress = (progress - 0.8F) / 0.2F;

            int burstParticles = 10 + (int) (finalProgress * 30);
            CastVisualUtil.burst(level, body, affected, ParticleTypes.PORTAL, burstParticles,
                    0.5D, CastVisualUtil.REFERENCE_HEIGHT * 0.5D, 0.5D, 0.2D);
        }
    }

    @Override
    public boolean canCastIn(ServerLevel level) {
        return level.dimension() != Level.END;
    }

    @Override
    public @Nullable Component getCastBlockedReason(Player caster, @Nullable LivingEntity target) {
        if (caster.hasEffect(ModSpellEffects.MEGAMORPHED)) {
            return Component.translatable("message.runic_odyssey.nether_shift_caster_too_large");
        }
        if (target != null && target.hasEffect(ModSpellEffects.MEGAMORPHED)) {
            return Component.translatable("message.runic_odyssey.nether_shift_target_too_large");
        }
        return null;
    }

    @Override
    public SpellCastMode getShiftCastMode() {
        return SpellCastMode.TARGET_ENTITY;
    }

    @Override
    public int getCost(int power) {
        return COST * power;
    }

    @Override
    public int getCooldown(int power) {
        return COOLDOWN;
    }

    @Override
    public int getCastingTime(int power) {
        return CASTING_TIME;
    }

    @Override
    public double getTargetingRange(int power) {
        return RANGE;
    }

    @Override
    public List<SpellStat> getStats() {
        return List.of(
                SpellStat.of("duration", Unit.DURATION, NetherShiftSpell::getTetherDuration));
    }

    @Override
    public List<Component> getNotes(int minPower, int maxPower) {
        return List.of(Component.translatable("spell.runic_odyssey.nether_shift_spell.note"));
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.VOID;
    }

    private void handleShift(ServerLevel level, Player caster, LivingEntity target, int power) {
        boolean inNether = level.dimension() == Level.NETHER;

        if (inNether) {
            // shifting Nether -> Overworld with no tether active: a plain one-off move
            MinecraftServer server = level.getServer();
            if (server == null) return;
            ServerLevel overworld = server.getLevel(Level.OVERWORLD);
            if (overworld == null) return;

            int x = (int) (target.getX() * 8.0); // 1 block in the nether is worth 8 in the overworld
            int z = (int) (target.getZ() * 8.0);
            BlockPos pos = SafeSpotUtil.findOrCarve(overworld, target, caster, x, z);
            if (pos == null) {
                notifyNoSafeSpot(caster, target);
                return;
            }
            TeleportUtil.teleport(level, overworld, target, pos, target.getYRot(), target.getXRot());
            return;
        }


        boolean shifted = TeleportUtil.sendAway(level, target, caster, Level.NETHER, ModSpellEffects.OVERWORLD_TETHER,
                getTetherDuration(power));
        if (!shifted) {
            notifyNoSafeSpot(caster, target);
        }
    }

    private static int getTetherDuration(int power) {
        int additionalDuration = (power > 1) ? (BASE_TETHER_DURATION * (power*2)) : 0;
        return BASE_TETHER_DURATION + additionalDuration;
    }

    private void notifyNoSafeSpot(Player caster, LivingEntity target) {
        Component message = Component.translatable("message.runic_odyssey.nether_shift_no_safe_spot");
        caster.displayClientMessage(message, true);
        if (target instanceof Player targetPlayer && targetPlayer != caster) {
            targetPlayer.displayClientMessage(message, true);
        }
    }
}
