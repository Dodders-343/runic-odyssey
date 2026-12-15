package com.dodsleystudio.runicodyssey.block;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.block.entity.DimensionDoorBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RunicOdyssey.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DimensionDoorBlockEntity>> DIMENSION_DOOR =
            BLOCK_ENTITY_TYPES.register("dimension_door", () ->
                    BlockEntityType.Builder.of(DimensionDoorBlockEntity::new, ModBlocks.DIMENSION_DOOR.get()).build(null));

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITY_TYPES.register(modEventBus);
    }
}
