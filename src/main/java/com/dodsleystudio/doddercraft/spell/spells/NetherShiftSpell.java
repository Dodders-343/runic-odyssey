package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.network.PortalWobblePacket;
import com.dodsleystudio.doddercraft.spell.*;
import com.dodsleystudio.doddercraft.particle.ParticleShapeUtil;
import com.dodsleystudio.doddercraft.spell.data.SpellCastModeEnum;
import com.dodsleystudio.doddercraft.spell.data.SpellDomain;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import com.dodsleystudio.doddercraft.spell.util.TeleportUtil;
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

public class NetherShiftSpell implements Spell {
    private static final int COST = 2;
    private static final int COOLDOWN = 200;
    private static final int CASTING_TIME = 60;
    private static final double RANGE = 5;
    private static final int BASE_TETHER_DURATION = 1200;

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        handleShift(level, player, power);
    }

    @Override
    public void castOnEntity(ServerLevel level, Player caster, LivingEntity target, int power) {
        handleShift(level, target, power);
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        LivingEntity affected = target != null ? target : caster;

        if (!affected.isAlive()) { return; }

        float progress = getCastingProgress(power, remainingUseDuration);

        Vec3 center = affected.position();
        double centerY = center.y + affected.getBbHeight() * 0.5D;

        int elapsedTicks = getCastingTime(power) - remainingUseDuration;
        SoundShapeUtil.risingOverTime(level, SoundEvents.PORTAL_AMBIENT, center, elapsedTicks, progress, 10);

        // === Growing portal particles ===
        int particleCount = 5 + (int) (progress * 30);
        level.sendParticles(ParticleTypes.PORTAL, affected.getX(), centerY, affected.getZ(), particleCount,
                0.3D, 0.3D, 0.3D, 0.05D);

        // === Growing portal helix ===
        double rotationOffset = level.getGameTime() * 0.25D;
        ParticleShapeUtil.helixRising(level, center, 0.75, 2.0, 3, 20,
                1.5, ParticleTypes.REVERSE_PORTAL, rotationOffset, progress);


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
            level.sendParticles(ParticleTypes.PORTAL, affected.getX(), centerY, affected.getZ(), burstParticles,
                    0.5D, affected.getBbHeight() * 0.5D, 0.5D, 0.2D
            );
        }
    }

    @Override
    public boolean canCastIn(ServerLevel level) {
        return level.dimension() != Level.END;
    }

    @Override
    public SpellCastModeEnum getShiftCastMode() {
        return SpellCastModeEnum.TARGET_ENTITY;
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
    public Component getDisplayName() {
        return Component.translatable("spell.doddercraft.nether_shift_spell").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.VOID;
    }

    private void handleShift(ServerLevel level,  LivingEntity target, int power) {
        boolean inNether = level.dimension() == Level.NETHER;

        if (inNether) {
            // shifting Nether -> Overworld with no tether active: a plain one-off move
            MinecraftServer server = level.getServer();
            if (server == null) return;
            ServerLevel overworld = server.getLevel(Level.OVERWORLD);
            if (overworld == null) return;

            int x = (int) (target.getX() * 8.0); // 1 block in the nether is worth 8 in the overworld
            int z = (int) (target.getZ() * 8.0);
            BlockPos pos = TeleportUtil.findSafePos(overworld, x, z);
            TeleportUtil.teleport(level, overworld, target, pos, target.getYRot(), target.getXRot());
            return;
        }


        int additionalDuration = (power > 1) ? (BASE_TETHER_DURATION * (power*2)) : 0;
        TeleportUtil.sendAway(level, target, Level.NETHER, ModSpellEffects.OVERWORLD_TETHER, BASE_TETHER_DURATION + additionalDuration);
    }
}
