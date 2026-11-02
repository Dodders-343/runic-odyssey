package com.dodsleystudio.runicodyssey.datagen;

import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Set;
import java.util.stream.Stream;

public class ModBlockLootSubProvider extends BlockLootSubProvider {

    public ModBlockLootSubProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        // Vanilla override
        this.add(Blocks.SCULK, createSilkTouchDispatchTable(
                Blocks.SCULK,
                LootItem.lootTableItem(ModItems.SCULK_DUST.get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
        ));

        // Mod blocks
        this.dropSelf(ModBlocks.RUNIC_ENGRAVER.get());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return Stream.concat(
                Stream.of(Blocks.SCULK),
                ModBlocks.BLOCKS.getEntries().stream().map(DeferredHolder::value)
        ).toList();
    }
}
