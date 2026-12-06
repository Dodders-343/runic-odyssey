package com.dodsleystudio.runicodyssey.spell.sage_domain.size;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.particle.ParticleShapeUtil;
import com.dodsleystudio.runicodyssey.spell.common.SphereAoeUtil;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.SweepAttackEvent;

import javax.annotation.Nullable;

// Every swing of a Megamorphed player strikes everything in a sphere of the mining radius: around the target when
// hitting a creature, where the swing lands on a block, or at the end of its reach when it hits nothing
// (see MegamorphSwingPacket)
@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class MegamorphedAttackEvents {

    private static final float EDGE_DAMAGE = 0.5f; // damage at the sphere's edge, as a share of the damage at its centre
    private static final float BASE_KNOCKBACK = 0.4f;
    private static final int RING_POINTS_PER_BLOCK = 4;

    // Before the hit itself, while the swing's charge is still readable: vanilla resets it as the attack begins.
    // Lowest priority, so a mod that cancels the attack cancels the strike too.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAttackEntity(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        Entity target = event.getTarget();
        // Vanilla resets the cooldown for this swing itself, so the strike leaves it alone
        strike(player, target.getBoundingBox().getCenter(), target, false);
    }

    // Clicking a block still mines it, and also strikes where the swing landed, so a giant can hit the creatures
    // around its feet. Once per click: START doesn't repeat while the button is held.
    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        strike(player, clickedPoint(player, event.getPos(), event.getFace()), null, true);
    }

    // The strike replaces the sword sweep, so a sword doesn't hit twice
    @SubscribeEvent
    public static void onSweep(SweepAttackEvent event) {
        if (event.getEntity().hasEffect(ModSpellEffects.MEGAMORPHED)) {
            event.setSweeping(false);
        }
    }

    // Strikes every creature touching the sphere except the player and the creature the swing hit directly. Damage
    // follows vanilla's swing: attack damage scaled by charge, plus each creature's own enchantment bonus, then falls
    // off towards the edge. Off-target swings reset the attack cooldown when they hit something, so clicking fast only
    // lands weak strikes.
    public static void strike(ServerPlayer player, Vec3 center, @Nullable Entity directTarget, boolean resetsCooldown) {
        SizeProfile profile = SizeProfile.of(player.getEffect(ModSpellEffects.MEGAMORPHED));
        if (profile == null || profile.miningRadius() <= 0) return;

        ServerLevel level = player.serverLevel();
        double radius = profile.miningRadius();
        float charge = player.getAttackStrengthScale(0.5f);
        float baseDamage = (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float knockback = BASE_KNOCKBACK + 0.5f * (float) player.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
        DamageSource source = player.damageSources().playerAttack(player);

        int hits = 0;
        for (LivingEntity creature : SphereAoeUtil.getLivingEntitiesTouchingSphere(level, center, radius)) {
            if (creature == player || creature == directTarget || creature.isSpectator()) continue;

            float enchantBonus = EnchantmentHelper.modifyDamage(level, player.getWeaponItem(), creature, source, baseDamage) - baseDamage;
            float damage = baseDamage * (0.2f + charge * charge * 0.8f) + enchantBonus * charge;

            double edgeShare = Math.min(1.0, Math.sqrt(SphereAoeUtil.distanceSqrToBox(creature.getBoundingBox(), center)) / radius);
            float falloff = 1.0f - (1.0f - EDGE_DAMAGE) * (float) edgeShare;

            if (creature.hurt(source, damage * falloff)) {
                hits++;
                // Away from the centre; knockback pushes against the direction it's given
                double dx = center.x - creature.getX();
                double dz = center.z - creature.getZ();
                if (dx * dx + dz * dz > 1.0E-4) {
                    creature.knockback(knockback * falloff, dx, dz);
                }
            }
        }

        if (hits == 0) return;

        if (resetsCooldown) {
            player.resetAttackStrengthTicker();
        }
        level.playSound(null, center.x, center.y, center.z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0f, 0.8f);
        ParticleShapeUtil.ringAt(level, center, radius, (int) (RING_POINTS_PER_BLOCK * radius), ParticleTypes.CLOUD, 0);
    }

    // A swing that hit nothing, reported by the client: strikes at the end of the player's reach, or where that reach
    // meets a block if the server sees one the client missed
    public static void strikeAtReach(ServerPlayer player) {
        HitResult reach = player.pick(player.entityInteractionRange(), 1.0f, false);
        strike(player, reach.getLocation(), null, true);
    }

    // Where the swing met the block: the server's own ray if it lands on that block, otherwise the clicked face's centre
    private static Vec3 clickedPoint(ServerPlayer player, BlockPos pos, @Nullable Direction face) {
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0f, false);
        if (hit instanceof BlockHitResult blockHit && blockHit.getType() == HitResult.Type.BLOCK && blockHit.getBlockPos().equals(pos)) {
            return blockHit.getLocation();
        }
        Vec3 blockCenter = Vec3.atCenterOf(pos);
        return face == null ? blockCenter : blockCenter.relative(face, 0.5);
    }
}
