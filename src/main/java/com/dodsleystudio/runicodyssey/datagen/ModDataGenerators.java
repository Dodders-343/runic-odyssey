package com.dodsleystudio.runicodyssey.datagen;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class ModDataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        var packOutput = generator.getPackOutput();
        var lookupProvider = event.getLookupProvider();
        //var existingFileHelper = event.getExistingFileHelper();

        // Recipes
        generator.addProvider(event.includeServer(), new CraftingRecipeProvider(packOutput, lookupProvider));
        generator.addProvider(event.includeServer(), new RunicEngravingRecipeProvider(packOutput, lookupProvider));

        // Loot Tables
        generator.addProvider(event.includeServer(), new ModLootTableProvider(packOutput, lookupProvider));

        // For future addition when necessary
        // generator.addProvider(event.includeClient(), new ModItemModelProvider(packOutput, existingFileHelper));
        // generator.addProvider(event.includeServer(), new ModAdvancementProvider(packOutput, lookupProvider, existingFileHelper));
    }
}