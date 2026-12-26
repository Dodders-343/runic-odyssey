package com.dodsleystudio.runicodyssey.spell.registry;

import com.dodsleystudio.runicodyssey.RunicOdyssey;

import com.dodsleystudio.runicodyssey.spell.void_domain.DragonsBreathProjectile;
import com.dodsleystudio.runicodyssey.spell.frost_domain.FreezingSphereProjectile;
import com.dodsleystudio.runicodyssey.spell.frost_domain.FrostSnowball;
import com.dodsleystudio.runicodyssey.spell.frost_domain.SummonedSnowGolem;
import com.dodsleystudio.runicodyssey.spell.stone_domain.RaisedBlockEntity;
import com.dodsleystudio.runicodyssey.spell.storm_domain.SummonedBreeze;
import com.dodsleystudio.runicodyssey.spell.tide_domain.SummonedGuardian;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSpellEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, RunicOdyssey.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<RaisedBlockEntity>> RAISED_BLOCK =
            ENTITY_TYPES.register("raised_block", () -> EntityType.Builder.of(RaisedBlockEntity::new, MobCategory.MISC)
                    .sized(0.95F, 0.95F)
                    .clientTrackingRange(10)
                    .build("raised_block"));

    public static final DeferredHolder<EntityType<?>, EntityType<FreezingSphereProjectile>> FREEZING_SPHERE_PROJECTILE =
            ENTITY_TYPES.register("freezing_sphere_projectile", () ->
                    EntityType.Builder.<FreezingSphereProjectile>of(FreezingSphereProjectile::new, MobCategory.MISC)
                            .sized(0.5F, 0.5F)
                            .clientTrackingRange(10)
                            .updateInterval(10)
                            .build("freezing_sphere_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<DragonsBreathProjectile>> DRAGONS_BREATH_PROJECTILE =
            ENTITY_TYPES.register("dragons_breath_projectile", () ->
                    EntityType.Builder.<DragonsBreathProjectile>of(DragonsBreathProjectile::new, MobCategory.MISC)
                            .sized(1.0F, 1.0F)
                            .clientTrackingRange(10)
                            .updateInterval(10)
                            .build("dragons_breath_projectile"));

    public static final DeferredHolder<EntityType<?>, EntityType<SummonedSnowGolem>> SUMMONED_SNOW_GOLEM =
            ENTITY_TYPES.register("summoned_snow_golem", () ->
                    EntityType.Builder.<SummonedSnowGolem>of(SummonedSnowGolem::new, MobCategory.MISC)
                            .sized(0.7F, 1.9F)
                            .eyeHeight(1.7F)
                            .immuneTo(Blocks.POWDER_SNOW)
                            .clientTrackingRange(8)
                            .build("summoned_snow_golem"));

    public static final DeferredHolder<EntityType<?>, EntityType<FrostSnowball>> FROST_SNOWBALL =
            ENTITY_TYPES.register("frost_snowball", () ->
                    EntityType.Builder.<FrostSnowball>of(FrostSnowball::new, MobCategory.MISC)
                            .sized(0.25F, 0.25F)
                            .clientTrackingRange(4)
                            .updateInterval(10)
                            .build("frost_snowball"));

    // The size matches a vanilla Breeze
    public static final DeferredHolder<EntityType<?>, EntityType<SummonedBreeze>> SUMMONED_BREEZE =
            ENTITY_TYPES.register("summoned_breeze", () ->
                    EntityType.Builder.<SummonedBreeze>of(SummonedBreeze::new, MobCategory.MISC)
                            .sized(0.6F, 1.77F)
                            .eyeHeight(1.3452F)
                            .clientTrackingRange(10)
                            .build("summoned_breeze"));

    // The size matches a vanilla Guardian
    public static final DeferredHolder<EntityType<?>, EntityType<SummonedGuardian>> SUMMONED_GUARDIAN =
            ENTITY_TYPES.register("summoned_guardian", () ->
                    EntityType.Builder.<SummonedGuardian>of(SummonedGuardian::new, MobCategory.MISC)
                            .sized(0.85F, 0.85F)
                            .eyeHeight(0.425F)
                            .passengerAttachments(0.975F)
                            .clientTrackingRange(8)
                            .build("summoned_guardian"));

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}
