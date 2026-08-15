package com.dodsleystudio.doddercraft.entity;

import com.dodsleystudio.doddercraft.entity.entities.RaisedBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, "doddercraft");

    public static final DeferredHolder<EntityType<?>, EntityType<RaisedBlockEntity>> RAISED_BLOCK =
            ENTITY_TYPES.register("raised_block", () -> EntityType.Builder.of(RaisedBlockEntity::new, MobCategory.MISC)
                    .sized(0.95F, 0.95F)
                    .clientTrackingRange(10)
                    .build("raised_block"));

    public static void register(IEventBus modEventBus) {
        ENTITY_TYPES.register(modEventBus);
    }
}
