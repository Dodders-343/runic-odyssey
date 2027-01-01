package com.dodsleystudio.runicodyssey.spell.flame_domain;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.common.CastVisualUtil;
import com.dodsleystudio.runicodyssey.spell.common.LoadedChunkUtil;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import com.dodsleystudio.runicodyssey.spell.storm_domain.WindwalkingEvents;
import com.dodsleystudio.runicodyssey.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class TrailblazingEffect extends MobEffect {
    private static final double BASE_SPEED_BONUS = 0.3D;
    private static final double SPEED_BONUS_PER_LEVEL = 0.1D;
    private static final double BASE_SPRINT_BONUS = 0.5D;
    private static final double SPRINT_BONUS_PER_LEVEL = 0.25;
    private static final double STEP_BONUS = 0.4D; // 0.6 -> a full block

    private static final ResourceLocation SPEED_ID = id("trailblazing_speed");
    private static final ResourceLocation STEP_ID = id("trailblazing_step");
    private static final ResourceLocation SPRINT_ID = id("trailblazing_sprint");

    // Jet Jump: a short burst of creative-style flight, taken off by double-jumping mid-sprint
    private static final int BASE_JET_JUMP_TICKS = 20;
    private static final int JET_JUMP_TICKS_PER_POWER = 10;
    private static final int COOLDOWN_TICKS = 100;

    // Sprint-flying at this is about 9 blocks a second, slower than a Trailblazing sprint
    private static final float FLYING_SPEED = 0.02F;
    private static final float WINDWALK_BONUS = 0.01F;
    private static final float CREATIVE_FLYING_SPEED = 0.05F;

    // Anyone allowed to fly takes no fall damage, so the Jet Jump is withdrawn once a fall goes past a plain jump
    private static final float MAX_TAKEOFF_FALL = 1.5F;

    private static final int WHIRL_DURATION_TICKS = 10;
    private static final double WHIRL_RADIUS = 0.75D;
    private static final double WHIRL_DEPTH = 1.5D;
    private static final int WHIRL_MAX_POINTS = 15;

    private static final int JET_SOUND_INTERVAL_TICKS = 5;

    private static final String JET_JUMP_TICKS_KEY = "runic_odyssey_trailblaze_jet_jump_ticks";

    private static final ResourceLocation JET_JUMP_ID = id("trailblazing_jet_jump");
    private static final AttributeModifier JET_JUMP =
            new AttributeModifier(JET_JUMP_ID, 1.0D, AttributeModifier.Operation.ADD_VALUE);

    private static final int WATER_RUN_MIN_AMPLIFIER = 1;
    private static final double MOVING_SPEED_SQR = 1.0E-4D;

    private static final float BURN_SECONDS = 5.0F;
    private static final double BURN_REACH = 0.3D;
    private static final double SNOW_MELT_REACH = 1.0D;

    private enum Phase { FLYING, SPENT, COOLING }

    // No entry means the Jet Jump is ready
    private static class State {
        Phase phase = Phase.FLYING;
        int flownTicks;
        long readyAt;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    public TrailblazingEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF6A00);

        addAttributeModifier(Attributes.MOVEMENT_SPEED, SPEED_ID, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                TrailblazingEffect::speedBonus);
        addAttributeModifier(Attributes.STEP_HEIGHT, STEP_ID, AttributeModifier.Operation.ADD_VALUE,
                amplifier -> STEP_BONUS);
    }

    @Override
    public void removeAttributeModifiers(AttributeMap attributeMap) {
        super.removeAttributeModifiers(attributeMap);

        AttributeInstance speed = attributeMap.getInstance(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SPRINT_ID);
    }

    private static double speedBonus(int amplifier) {
        return BASE_SPEED_BONUS + SPEED_BONUS_PER_LEVEL * amplifier;
    }

    private static double sprintBonus(int amplifier) {
        return BASE_SPRINT_BONUS + SPRINT_BONUS_PER_LEVEL * amplifier;
    }

    // A mount can't sprint, so while ridden its speed bonus is swapped for the larger sprint one
    static void setMountSpeed(LivingEntity entity, boolean ridden, int amplifier) {
        AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;

        AttributeModifier current = speed.getModifier(SPEED_ID);
        double bonus = ridden ? sprintBonus(amplifier) : speedBonus(amplifier);
        if (current == null || current.amount() == bonus) return;

        speed.removeModifier(SPEED_ID);
        speed.addPermanentModifier(
                new AttributeModifier(SPEED_ID, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    static void setSprintBoost(LivingEntity entity, boolean boosted, int amplifier) {
        AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null || boosted == speed.hasModifier(SPRINT_ID)) return;

        if (boosted) {
            speed.addTransientModifier(new AttributeModifier(
                    SPRINT_ID, sprintBonus(amplifier), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else {
            speed.removeModifier(SPRINT_ID);
        }
    }

    // Still false at the start of a sprint's first tick, which is how onSprintStart spots it
    static boolean isSprintBoosted(LivingEntity entity) {
        AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        return speed != null && speed.hasModifier(SPRINT_ID);
    }

    // Asked on both sides: the client moves players and ridden mounts, and the server checks them
    public static boolean canRunOnWater(LivingEntity entity) {
        MobEffectInstance trailblazing = entity.getEffect(ModSpellEffects.TRAILBLAZING);
        if (trailblazing == null || trailblazing.getAmplifier() < WATER_RUN_MIN_AMPLIFIER || entity.isPassenger()) {
            return false;
        }

        if (entity instanceof Player) return entity.isSprinting();
        if (entity.getControllingPassenger() instanceof Player rider) return rider.xxa != 0 || rider.zza != 0;

        return entity.getDeltaMovement().horizontalDistanceSqr() > MOVING_SPEED_SQR;
    }

    static boolean isRunningOnWater(LivingEntity entity) {
        return entity.onGround() && !entity.isInWater() && canRunOnWater(entity)
                && entity.level().getBlockState(BlockPos.containing(entity.position().subtract(0, 0.1D, 0)))
                        .is(Blocks.WATER);
    }

    // path is the space the entity has just run through
    static void scorch(ServerLevel level, LivingEntity entity, AABB path) {
        // A ridden mount acts on its rider's behalf
        Player owner = entity.getControllingPassenger() instanceof Player rider ? rider
                : entity instanceof Player self ? self : null;

        meltSnowAndIce(level, entity, owner, path);
        igniteInPath(level, entity, owner, path);
    }

    private static void meltSnowAndIce(ServerLevel level, LivingEntity entity, @Nullable Player owner, AABB path) {
        AABB area = path.inflate(SNOW_MELT_REACH, 0, SNOW_MELT_REACH);
        int feet = Mth.floor(path.minY + 0.01D);

        for (BlockPos pos : BlockPos.betweenClosed(
                Mth.floor(area.minX), feet - 1, Mth.floor(area.minZ),
                Mth.floor(area.maxX), feet + 1, Mth.floor(area.maxZ))) {
            BlockState state = LoadedChunkUtil.getBlockState(level, pos);
            if (state == null) continue;

            boolean snow = state.is(Blocks.SNOW);
            if (!snow && !TrailblazingTracker.isMeltableIce(state)) continue;
            if (owner != null && !level.mayInteract(owner, pos)) continue;

            if (snow) {
                level.removeBlock(pos, false);
            } else {
                TrailblazingTracker.meltBehind(level, pos.immutable(), entity);
            }
        }
    }

    // Pets and summons burn too, but not the entity's own mount or rider
    private static void igniteInPath(ServerLevel level, LivingEntity entity, @Nullable Player owner, AABB path) {
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                path.inflate(BURN_REACH, 0, BURN_REACH),
                target -> target != entity
                        && target.isAlive()
                        && !target.isSpectator()
                        && !target.fireImmune()
                        && !(target instanceof ArmorStand)
                        && !target.isPassengerOfSameVehicle(entity));

        for (LivingEntity target : targets) {
            if (target instanceof Player other && !canBurnPlayer(level, owner, other)) continue;

            FlameDomainUtil.igniteEntity(target, owner != null ? owner : entity, BURN_SECONDS);
        }
    }

    private static boolean canBurnPlayer(ServerLevel level, @Nullable Player owner, Player target) {
        if (target.isCreative()) return false;

        return owner != null ? owner.canHarmPlayer(target) : level.getServer().isPvpAllowed();
    }

    static int getJetJumpTicks(int power) {
        return BASE_JET_JUMP_TICKS + JET_JUMP_TICKS_PER_POWER * (power - 1);
    }

    // The effect's amplifier can't tell powers apart, so the Jet Jump time is noted at cast
    static void setJetJumpTicks(LivingEntity entity, int power) {
        entity.getPersistentData().putInt(JET_JUMP_TICKS_KEY, getJetJumpTicks(power));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        if (player.isCreative() || player.isSpectator()) {
            removeModifier(player);
            STATES.remove(player.getUUID());
            return;
        }

        boolean trailblazing = player.hasEffect(ModSpellEffects.TRAILBLAZING);
        boolean tooHeavy = player.hasEffect(ModSpellEffects.MEGAMORPHED);

        if (player.hasEffect(ModSpellEffects.WINDWALKING) && !tooHeavy) {
            boostWindwalk(player, trailblazing);
            return;
        }

        boolean canSprintFly = trailblazing && !tooHeavy && player.isSprinting() && !player.isPassenger();
        boolean flying = player.getAbilities().flying && hasModifier(player);
        State state = STATES.get(player.getUUID());

        if (state == null) {
            if (canSprintFly && flying) {
                STATES.put(player.getUUID(), new State());
                playLaunch(player);
            } else if (canSprintFly && player.fallDistance < MAX_TAKEOFF_FALL) {
                grant(player);
            } else {
                revoke(player);
            }
        } else if (state.phase == Phase.FLYING) {
            if (canSprintFly && flying && state.flownTicks < maxJetJumpTicks(player)) {
                state.flownTicks++;
                whirl(player);
                if (state.flownTicks % JET_SOUND_INTERVAL_TICKS == 0) {
                    playSound(player, SoundEvents.FIRECHARGE_USE, 0.7F);
                }
            } else {
                revoke(player);
                state.phase = Phase.SPENT;
            }
        } else if (state.phase == Phase.SPENT) {
            if (player.onGround() || player.isInWater() || player.isPassenger()) {
                state.phase = Phase.COOLING;
                state.readyAt = player.level().getGameTime() + COOLDOWN_TICKS;
            }
        } else if (player.level().getGameTime() >= state.readyAt) {
            STATES.remove(player.getUUID());
        }
    }

    static void warnIfTooHeavy(ServerPlayer player) {
        if (player.hasEffect(ModSpellEffects.MEGAMORPHED)) {
            player.displayClientMessage(Component.translatable("message.runic_odyssey.too_heavy_to_fly"), true);
        }
    }

    // Saved abilities would otherwise bring the player back still flying
    @SubscribeEvent
    public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            revoke(player);
            STATES.remove(player.getUUID());
        }
    }

    // Windwalking already flies without limit, so Trailblazing only makes it a little faster
    private static void boostWindwalk(ServerPlayer player, boolean trailblazing) {
        removeModifier(player);
        STATES.remove(player.getUUID());

        float normal = WindwalkingEvents.flightSpeed(player);
        float faster = normal + WINDWALK_BONUS;

        if (trailblazing && player.isSprinting() && player.getAbilities().flying) {
            setFlyingSpeed(player, faster);
            whirl(player);
        } else if (player.getAbilities().getFlyingSpeed() == faster) {
            setFlyingSpeed(player, normal);
        }
    }

    private static void grant(ServerPlayer player) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flight == null || flight.hasModifier(JET_JUMP_ID)) return;

        flight.addTransientModifier(JET_JUMP);
        player.getAbilities().setFlyingSpeed(FLYING_SPEED);
        player.onUpdateAbilities();
    }

    private static void revoke(ServerPlayer player) {
        if (!removeModifier(player)) return;

        if (!player.mayFly()) {
            player.getAbilities().flying = false;
        }
        player.getAbilities().setFlyingSpeed(CREATIVE_FLYING_SPEED);
        player.onUpdateAbilities();
    }

    private static boolean hasModifier(ServerPlayer player) {
        AttributeInstance flight = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        return flight != null && flight.hasModifier(JET_JUMP_ID);
    }

    private static boolean removeModifier(ServerPlayer player) {
        if (!hasModifier(player)) return false;

        player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT).removeModifier(JET_JUMP_ID);
        return true;
    }

    private static void setFlyingSpeed(ServerPlayer player, float speed) {
        if (player.getAbilities().getFlyingSpeed() == speed) return;

        player.getAbilities().setFlyingSpeed(speed);
        player.onUpdateAbilities();
    }

    private static int maxJetJumpTicks(ServerPlayer player) {
        return Math.max(BASE_JET_JUMP_TICKS, player.getPersistentData().getInt(JET_JUMP_TICKS_KEY));
    }

    private static void whirl(ServerPlayer player) {
        float progress = (player.tickCount % WHIRL_DURATION_TICKS) / (float) WHIRL_DURATION_TICKS;
        Vec3 waist = CastVisualUtil.pointOnBody(player, 0.25D);

        CastVisualUtil.helixFalling(player.serverLevel(), player, waist, ParticleTypes.FLAME, progress,
                WHIRL_RADIUS, WHIRL_DEPTH, WHIRL_MAX_POINTS);
    }

    private static void playLaunch(ServerPlayer player) {
        playSound(player, SoundEvents.FIRECHARGE_USE, 1.2F);
    }

    private static void playSound(ServerPlayer player, SoundEvent sound, float volume) {
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, volume, SoundShapeUtil.randomPitch(player.serverLevel()));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, path);
    }
}
