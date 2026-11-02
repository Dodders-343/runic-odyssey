package com.dodsleystudio.runicodyssey.block;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.block.blocks.RunicEngraverBlock;
import com.dodsleystudio.runicodyssey.block.blocks.SpellAirBlock;
import com.dodsleystudio.runicodyssey.spell.frost_domain.SpellIceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RunicOdyssey.MODID);

    public static final DeferredBlock<RunicEngraverBlock> RUNIC_ENGRAVER = BLOCKS.register("runic_engraver",
            () -> new RunicEngraverBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.EMERALD)
                            .strength(5.0F)
                            .sound(SoundType.AMETHYST)
                            .lightLevel(state -> 7)
            )
    );

    public static final DeferredBlock<SpellIceBlock> SPELL_ICE = BLOCKS.register("spell_ice",
            () -> new SpellIceBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.ICE)
                    .friction(0.98F)
                    .randomTicks()
                    .strength(0.5F)
                    .sound(SoundType.GLASS)
                    .noLootTable()
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isRedstoneConductor((state, level, pos) -> false)
            )
    );

    public static final DeferredBlock<SpellAirBlock> SPELL_AIR = BLOCKS.register("spell_air",
            () -> new SpellAirBlock(BlockBehaviour.Properties.of()
                    .noCollission()
                    .noLootTable()
                    .replaceable()
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)
                    .isValidSpawn((state, level, pos, type) -> false)
                    .isRedstoneConductor((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
            )
    );

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
