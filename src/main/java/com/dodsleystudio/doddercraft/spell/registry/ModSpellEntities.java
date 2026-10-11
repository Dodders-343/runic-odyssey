package com.dodsleystudio.doddercraft.spell.registry;

import com.dodsleystudio.doddercraft.spell.flame_domain.DragonsBreathProjectile;
import com.dodsleystudio.doddercraft.spell.frost_domain.FreezingSphereProjectile;
import com.dodsleystudio.doddercraft.spell.stone_domain.RaisedBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModSpellEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, "doddercraft");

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

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}
