package com.dodsleystudio.runicodyssey;

import com.dodsleystudio.runicodyssey.advancements.ModCriteriaTriggers;
import com.dodsleystudio.runicodyssey.block.ModBlockEntities;
import com.dodsleystudio.runicodyssey.block.ModBlocks;
import com.dodsleystudio.runicodyssey.command.ModCommands;
import com.dodsleystudio.runicodyssey.config.ModServerConfig;
import com.dodsleystudio.runicodyssey.item.ModDefaultComponents;
import com.dodsleystudio.runicodyssey.item.ModItems;
import com.dodsleystudio.runicodyssey.loot.ModLootModifiers;
import com.dodsleystudio.runicodyssey.menu.ModMenus;
import com.dodsleystudio.runicodyssey.recipe.ModRecipeTypes;
import com.dodsleystudio.runicodyssey.registry.ModDataComponents;
import com.dodsleystudio.runicodyssey.registry.ModSounds;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellAttachments;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEntities;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

@Mod(RunicOdyssey.MODID)
public class RunicOdyssey {
    public static final String MODID = "runic_odyssey";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RunicOdyssey(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, ModServerConfig.SPEC);

        // Core content registries
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModSpellEntities.register(modEventBus);
        ModSounds.register(modEventBus);

        // Behavior registries
        ModSpellEffects.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModSpellAttachments.register(modEventBus);
        ModRecipeTypes.register(modEventBus);
        ModCriteriaTriggers.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        // UI
        ModMenus.register(modEventBus);

        // Mod event bus listeners
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(ModDefaultComponents::modify);

        // Game event bus listeners
        NeoForge.EVENT_BUS.addListener(ModCommands::register);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModItems.RUNIC_ENGRAVER);
        }

        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.SCULK_DUST);
            event.accept(ModItems.IMPERFECT_DRAGONS_BREATH);
            ModItems.getBlankRunes().forEach(event::accept);
        }

        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            //event.accept(ModItems.WAND);
            ModItems.getSpellRunes().forEach(event::accept);
        }
    }
}
