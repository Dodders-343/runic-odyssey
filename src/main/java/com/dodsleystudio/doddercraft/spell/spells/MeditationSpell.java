package com.dodsleystudio.doddercraft.spell.spells;

import com.dodsleystudio.doddercraft.advancements.ModCriteriaTriggers;
import com.dodsleystudio.doddercraft.biome.ModBiomeTags;
import com.dodsleystudio.doddercraft.particle.ParticleEffectManager;
import com.dodsleystudio.doddercraft.particle.ParticleShapeUtil;
import com.dodsleystudio.doddercraft.particle.effect.HelixRisingEffect;
import com.dodsleystudio.doddercraft.spell.ModAttachments;
import com.dodsleystudio.doddercraft.spell.Spell;
import com.dodsleystudio.doddercraft.spell.SpellDomain;
import com.dodsleystudio.doddercraft.spell.data.SpiritualData;
import com.dodsleystudio.doddercraft.util.PlayerUtil;
import com.dodsleystudio.doddercraft.util.SoundShapeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

import static com.dodsleystudio.doddercraft.util.PlayerUtil.isWearingLeather;


public class MeditationSpell implements Spell {
    private static final int COST = 0;
    private static final int COOLDOWN = 20; // TODO: FINALISE A VALUE WHEN TESTING COMPLETE
    private static final int CASTING_TIME = 200; // 200 for 10 Seconds

    @Override
    public void cast(ServerLevel level, Player player, int power) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            //SpiritualData playerSpirit = player.getData(ModAttachments.SPIRITUAL_DATA);

            if (checkSageConditions(level, serverPlayer)) {
                handleSageUnlock(level, serverPlayer);
                return;
            }

            List<BlockPos> flames = checkFlameConditions(level, serverPlayer);
            boolean isInNether = level.dimension() == Level.NETHER;

            if (!ModAttachments.hasKnownDomain(serverPlayer, SpellDomain.FLAME)
                    && (!flames.isEmpty() || isInNether)) {
                handleFlameUnlock(level, serverPlayer, flames);
                return;
            }

                if (checkFrostConditions(level, serverPlayer)) {
                handleFrostUnlock(level, serverPlayer);
                return;
            }

            if (checkStormConditions(level, serverPlayer)) {
                handleStormUnlock(level, serverPlayer);
                return;
            }

            if (checkTideConditions(level, serverPlayer)) {
                handleTideUnlock(level, serverPlayer);
                return;
            }

            if (checkSculkConditions(level, serverPlayer)) {
                handleSculkUnlock(level, serverPlayer);
                return;
            }

            if (checkStoneConditions(level, serverPlayer)) {
                handleStoneUnlock(level, serverPlayer);
                return;
            }

            if (checkVoidConditions(level, serverPlayer)) {
                handleVoidUnlock(level, serverPlayer);
                return;
            }

            grantUnlockDomainHint(serverPlayer);

            //playerSpirit.addEnlightenment(2);

        }
    }

    @Override
    public void onCastTick(ServerLevel level, Player caster, LivingEntity target, int power, int remainingUseDuration) {
        if (!level.isClientSide() && caster instanceof ServerPlayer serverPlayer) {
            float progress = 1.0F - ((float) remainingUseDuration / CASTING_TIME);
            long seed = serverPlayer.getUUID().getLeastSignificantBits();

            if (checkSageConditions(level, serverPlayer)) {
                chargeUpDomainParticleEffect(level, serverPlayer, ParticleTypes.GLOW, progress, seed);
                return;
            }

            List<BlockPos> flames = checkFlameConditions(level, serverPlayer);
            boolean isInNether = level.dimension() == Level.NETHER;
            if (!ModAttachments.hasKnownDomain(serverPlayer, SpellDomain.FLAME)
                    && (!flames.isEmpty() || isInNether)) {
                chargeUpDomainParticleEffect(level, serverPlayer, ParticleTypes.SMALL_FLAME, progress, seed);
                return;
            }

            if (checkFrostConditions(level, serverPlayer)) {
                applyArtificialFreeze(serverPlayer);
                chargeUpDomainParticleEffect(level, serverPlayer, ParticleTypes.SNOWFLAKE, progress, seed);
                return;
            }

            if (checkStormConditions(level, serverPlayer)) {
                chargeUpDomainParticleEffect(level, serverPlayer, ParticleTypes.ELECTRIC_SPARK, progress, seed);
                return;
            }

            if (checkTideConditions(level, serverPlayer)) {
                chargeUpDomainParticleEffect(level, serverPlayer, ParticleTypes.DOLPHIN, progress, seed);
                return;
            }

            if (checkSculkConditions(level, serverPlayer)) {
                chargeUpDomainParticleEffect(level, serverPlayer, ParticleTypes.OMINOUS_SPAWNING, progress, seed);
                return;
            }

            if (checkStoneConditions(level, serverPlayer)) {
                chargeUpDomainParticleEffect(level, serverPlayer, ParticleTypes.ASH, progress, seed);
                return;
            }

            if (checkVoidConditions(level, serverPlayer)) {
                chargeUpDomainParticleEffect(level, serverPlayer, ParticleTypes.REVERSE_PORTAL, progress, seed);
                return;
            }

            chargeUpDomainParticleEffect(level, serverPlayer, ParticleTypes.ENCHANT, progress, seed);
        }
    }

    @Override
    public int getCost(int power) {
        return COST;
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
    public SoundEvent getCastSound() {
        // Overridden to handle playing different sounds on different unlocks
        return null;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("spell.doddercraft.meditation_spell").withStyle(getDomain().getColor());
    }

    @Override
    public SpellDomain getDomain() {
        return SpellDomain.SAGE;
    }

    // === SAGE DOMAIN ===
    private boolean checkSageConditions(ServerLevel level, ServerPlayer player) {
        return !ModAttachments.hasKnownDomain(player, SpellDomain.SAGE)
                && level.dimension() == Level.OVERWORLD;
    }

    private void handleSageUnlock(ServerLevel level, ServerPlayer player) {
        // Mechanical
        ModAttachments.addKnownDomain(player, SpellDomain.SAGE);
        ModCriteriaTriggers.SAGE_KNOWLEDGE_GAINED.get().trigger(player);

        // Visual
        unlockDomainParticleEffect(level, player, ParticleTypes.HAPPY_VILLAGER);
        player.displayClientMessage(
                Component.translatable("message.doddercraft.unlock_sage_domain.success").withStyle(SpellDomain.SAGE.getColor()),
                true
        );

        // Audio
        playUnlockSound(level, player, SpellDomain.SAGE);
    }


    // === FLAME DOMAIN ===
    private List<BlockPos> checkFlameConditions(ServerLevel level, ServerPlayer player) {
        List<BlockPos> matches = new ArrayList<>();

        if (ModAttachments.hasKnownDomain(player, SpellDomain.FLAME)) {
            return matches; // already known, nothing to check
        }

        BlockPos origin = player.blockPosition();

        for (BlockPos pos : BlockPos.betweenClosed(
                origin.offset(-2, -2, -2),
                origin.offset(2, 2, 2))) {

            BlockState state = level.getBlockState(pos);

            boolean isFire = state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE);
            boolean isLitCampfire = (state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE))
                    && state.getValue(CampfireBlock.LIT);

            if (isFire || isLitCampfire) {
                matches.add(pos.immutable());
            }
        }

        return matches;
    }

    private void handleFlameUnlock(ServerLevel level, ServerPlayer player, List<BlockPos> flames) {
        for (BlockPos pos : flames) {
            BlockState state = level.getBlockState(pos);

            if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            } else if (state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE)) {
                level.setBlockAndUpdate(pos, state.setValue(CampfireBlock.LIT, false));
            }

            level.playSound(null, pos.getX(), pos.getY(), pos.getZ(),
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.75F, 1.0F);
        }

        if (flames.size() >= 4 || level.dimension() == Level.NETHER) {
            // Mechanical
            ModAttachments.addKnownDomain(player, SpellDomain.FLAME);
            ModCriteriaTriggers.FLAME_KNOWLEDGE_GAINED.get().trigger(player);

            // Visual
            unlockDomainParticleEffect(level, player, ParticleTypes.FLAME);
            player.displayClientMessage(
                    Component.translatable("message.doddercraft.unlock_flame_domain.success").withStyle(SpellDomain.FLAME.getColor()),
                    true
            );

            // Audio
            playUnlockSound(level, player, SpellDomain.FLAME);
        }  else {
            player.displayClientMessage(
                    Component.translatable("message.doddercraft.unlock_flame_domain.failure"),
                    true
            );
        }
    }


    // === FROST DOMAIN ===
    private boolean checkFrostConditions(ServerLevel level, ServerPlayer player) {
        if (ModAttachments.hasKnownDomain(player, SpellDomain.FROST)) {
            return false; // already known, nothing to check
        }

        boolean isWearingAnyLeather = isWearingLeather(player, EquipmentSlot.HEAD)
                || isWearingLeather(player, EquipmentSlot.CHEST)
                || isWearingLeather(player, EquipmentSlot.LEGS)
                || isWearingLeather(player, EquipmentSlot.FEET);

        BlockPos pos = player.blockPosition();
        boolean isInFrostUnlockableBiome = level.getBiome(pos).is(ModBiomeTags.FROST_DOMAIN_UNLOCKABLE);
        boolean isHighUp = pos.getY() >= 100;

        return !isWearingAnyLeather
                && isInFrostUnlockableBiome
                && isHighUp;
    }

    private void handleFrostUnlock(ServerLevel level, ServerPlayer player) {
        // Mechanical
        ModAttachments.addKnownDomain(player, SpellDomain.FROST);
        ModCriteriaTriggers.FROST_KNOWLEDGE_GAINED.get().trigger(player);

        // Visual
        unlockDomainParticleEffect(level, player, ParticleTypes.SMALL_GUST);
        player.displayClientMessage(
                Component.translatable("message.doddercraft.unlock_frost_domain.success").withStyle(SpellDomain.FROST.getColor()),
                true
        );

        // Audio
        playUnlockSound(level, player, SpellDomain.FROST);
    }


    // === STORM DOMAIN ===
    private boolean checkStormConditions(ServerLevel level, ServerPlayer player) {
        if (ModAttachments.hasKnownDomain(player, SpellDomain.STORM)) {
            return false; // already known, nothing to check
        }

        if (!level.isThundering()) {
            return false;
        }

        BlockPos pos = player.blockPosition();
        boolean isHighUp = pos.getY() >= 100;

        return player.isInWaterOrRain() && isHighUp;
    }

    private void handleStormUnlock(ServerLevel level, ServerPlayer player) {
        // Mechanical
        ModAttachments.addKnownDomain(player, SpellDomain.STORM);
        ModCriteriaTriggers.STORM_KNOWLEDGE_GAINED.get().trigger(player);

        // Visual
        unlockDomainParticleEffect(level, player, ParticleTypes.ELECTRIC_SPARK);

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
        assert lightning != null;
        lightning.moveTo(player.getX(), player.getY(), player.getZ());
        lightning.setVisualOnly(true);
        level.addFreshEntity(lightning);

        player.displayClientMessage(
                Component.translatable("message.doddercraft.unlock_storm_domain.success").withStyle(SpellDomain.STORM.getColor()),
                true
        );

        // Audio
        playUnlockSound(level, player, SpellDomain.STORM);
    }


    // === TIDE DOMAIN ===
    private boolean checkTideConditions(ServerLevel level, ServerPlayer player) {
        if (ModAttachments.hasKnownDomain(player, SpellDomain.TIDE)) {
            return false; // already known, nothing to check
        }

        if (!player.isUnderWater()) {
            return false; // Player not underwater, don't check for Ocean Monument
        }

        // Player must be within an Ocean Monument
        return PlayerUtil.isInsideStructure(level, player, BuiltinStructures.OCEAN_MONUMENT);
    }

    private void handleTideUnlock(ServerLevel level, ServerPlayer player) {
        // Mechanical
        ModAttachments.addKnownDomain(player, SpellDomain.TIDE);
        ModCriteriaTriggers.TIDE_KNOWLEDGE_GAINED.get().trigger(player);

        // Visual
        unlockDomainParticleEffect(level, player, ParticleTypes.BUBBLE_POP);
        player.displayClientMessage(
                Component.translatable("message.doddercraft.unlock_tide_domain.success").withStyle(SpellDomain.TIDE.getColor()),
                true
        );

        // Audio
        playUnlockSound(level, player, SpellDomain.TIDE);
    }


    // === STONE DOMAIN ===
    private boolean checkStoneConditions(ServerLevel level, ServerPlayer player) {
        if (ModAttachments.hasKnownDomain(player, SpellDomain.STONE)) {
            return false; // already known, nothing to check
        }

        if (level.dimension() != Level.OVERWORLD) { return false; }

        BlockPos pos = player.blockPosition();
        if (level.canSeeSky(pos)) { return false; }

        // Stone unlocks just above bedrock level (-60 to -64)
        return pos.getY() <= -59;
    }

    private void handleStoneUnlock(ServerLevel level, ServerPlayer player) {
        // Mechanical
        ModAttachments.addKnownDomain(player, SpellDomain.STONE);
        ModCriteriaTriggers.STONE_KNOWLEDGE_GAINED.get().trigger(player);

        // Visual
        DustParticleOptions stoneDust = new DustParticleOptions(
                new Vector3f(0.55F, 0.55F, 0.55F), // stone-gray
                1.2F
        );
        unlockDomainParticleEffect(level, player, stoneDust);
        player.displayClientMessage(
                Component.translatable("message.doddercraft.unlock_stone_domain.success").withStyle(SpellDomain.STONE.getColor()),
                true
        );

        // Audio
        playUnlockSound(level, player, SpellDomain.STONE);
    }


    // === VOID DOMAIN ===
    private boolean checkVoidConditions(ServerLevel level, ServerPlayer player) {
        if (ModAttachments.hasKnownDomain(player, SpellDomain.VOID)) {
            return false; // already known, nothing to check
        }

        if (level.dimension() != Level.OVERWORLD) {
            return false;
        }

        BlockPos pos = player.blockPosition();
        boolean isInStrongholdYRange = pos.getY() <= 20 && pos.getY() >= -40;
        if (!isInStrongholdYRange) {
            return false;
        }

        if (level.canSeeSky(pos)) {
            return false;
        }

        // Player must be within an End Stronghold
        return PlayerUtil.isInsideStructure(level, player, BuiltinStructures.STRONGHOLD);
    }

    private void handleVoidUnlock(ServerLevel level, ServerPlayer player) {
        // Mechanical
        ModAttachments.addKnownDomain(player, SpellDomain.VOID);
        ModCriteriaTriggers.VOID_KNOWLEDGE_GAINED.get().trigger(player);

        // Visual
        unlockDomainParticleEffect(level, player, ParticleTypes.DRAGON_BREATH);
        player.displayClientMessage(
                Component.translatable("message.doddercraft.unlock_void_domain.success").withStyle(SpellDomain.VOID.getColor()),
                true
        );

        // Audio
        playUnlockSound(level, player, SpellDomain.VOID);
    }


    // === SCULK DOMAIN ===
    private boolean checkSculkConditions(ServerLevel level, ServerPlayer player) {
        if (ModAttachments.hasKnownDomain(player, SpellDomain.SCULK)) {
            return false; // already known, nothing to check
        }

        if (level.dimension() != Level.OVERWORLD) {
            return false;
        }

        BlockPos pos = player.blockPosition();
        if (!level.getBiome(pos).is(Biomes.DEEP_DARK)) {
            return false;
        }

        return PlayerUtil.isInsideStructure(level, player, BuiltinStructures.ANCIENT_CITY);
    }

    private void handleSculkUnlock(ServerLevel level, ServerPlayer player) {
        // Mechanical
        ModAttachments.addKnownDomain(player, SpellDomain.SCULK);
        ModCriteriaTriggers.SCULK_KNOWLEDGE_GAINED.get().trigger(player);

        // Visual
        unlockDomainParticleEffect(level, player, ParticleTypes.SCULK_SOUL);
        player.displayClientMessage(
                Component.translatable("message.doddercraft.unlock_sculk_domain.success").withStyle(SpellDomain.SCULK.getColor()),
                true
        );

        // Audio
        playUnlockSound(level, player, SpellDomain.SCULK);
    }

    private void chargeUpDomainParticleEffect(ServerLevel level, ServerPlayer player,
                                              ParticleOptions particle, float progress, long seed) {
        ParticleShapeUtil.gatherInward(
                level, player.getEyePosition(), 5.0D, 2.5D,
                20, particle, progress, seed
        );
    }

    private void unlockDomainParticleEffect(ServerLevel level, ServerPlayer player, ParticleOptions particle) {
        ParticleEffectManager.register(new HelixRisingEffect(
                level,
                player.position(),
                0.75D,
                2.0,
                3,
                10,
                3.0D,
                particle,
                0.25D,
                20
        ));
    }

    private void applyArtificialFreeze(ServerPlayer serverPlayer) {
        int ticksToFreeze = serverPlayer.getTicksRequiredToFreeze();
        int current = serverPlayer.getTicksFrozen();
        int increment = 4;

        serverPlayer.setTicksFrozen(Math.min(current + increment, ticksToFreeze));
        serverPlayer.setIsInPowderSnow(true);
    }

    private void playUnlockSound(ServerLevel level, ServerPlayer player, SpellDomain domain) {
        float pitch = SoundShapeUtil.randomPitch(level);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                domain.getCastSound(), SoundSource.PLAYERS, 0.75F, pitch);
    }

    private void grantUnlockDomainHint(ServerPlayer player) {
        int domainCount = ModAttachments.countKnownDomains(player);
        if (domainCount >= 8) {
            player.displayClientMessage(Component.translatable("message.doddercraft.all_domains_unlocked"), false);
            return;
        }

        if (!ModAttachments.hasKnownDomain(player, SpellDomain.FLAME)) {
            player.displayClientMessage(
                    Component.translatable("advancement.doddercraft.unlock_flame_domain.description").withStyle(SpellDomain.FLAME.getColor()),
                    false
            );
            return;
        }

        if (!ModAttachments.hasKnownDomain(player, SpellDomain.FROST)) {
            player.displayClientMessage(
                    Component.translatable("advancement.doddercraft.unlock_frost_domain.description").withStyle(SpellDomain.FROST.getColor()),
                    false
            );
            return;
        }

        if (!ModAttachments.hasKnownDomain(player, SpellDomain.STORM)) {
            player.displayClientMessage(
                    Component.translatable("advancement.doddercraft.unlock_storm_domain.description").withStyle(SpellDomain.STORM.getColor()),
                    false
            );
            return;
        }

        if (!ModAttachments.hasKnownDomain(player, SpellDomain.TIDE)) {
            player.displayClientMessage(
                    Component.translatable("advancement.doddercraft.unlock_tide_domain.description").withStyle(SpellDomain.TIDE.getColor()),
                    false
            );
            return;
        }

        if (!ModAttachments.hasKnownDomain(player, SpellDomain.STONE)) {
            player.displayClientMessage(
                    Component.translatable("advancement.doddercraft.unlock_stone_domain.description").withStyle(SpellDomain.STONE.getColor()),
                    false
            );
            return;
        }

        if (!ModAttachments.hasKnownDomain(player, SpellDomain.VOID)) {
            player.displayClientMessage(
                    Component.translatable("advancement.doddercraft.unlock_void_domain.description").withStyle(SpellDomain.VOID.getColor()),
                    false
            );
            return;
        }

        if (domainCount == 7 && !ModAttachments.hasKnownDomain(player, SpellDomain.SCULK)) {
            player.displayClientMessage(
                    Component.translatable("advancement.doddercraft.unlock_sculk_domain.description").withStyle(SpellDomain.SCULK.getColor()),
                    false
            );
        }
    }
}
