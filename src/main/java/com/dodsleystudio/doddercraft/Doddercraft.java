package com.dodsleystudio.doddercraft;

import com.dodsleystudio.doddercraft.advancements.ModCriteriaTriggers;
import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.command.ModCommands;
import com.dodsleystudio.doddercraft.item.ModDefaultComponents;
import com.dodsleystudio.doddercraft.item.ModItems;
import com.dodsleystudio.doddercraft.loot.ModLootModifiers;
import com.dodsleystudio.doddercraft.menu.ModMenus;
import com.dodsleystudio.doddercraft.recipe.ModRecipeTypes;
import com.dodsleystudio.doddercraft.registry.ModDataComponents;
import com.dodsleystudio.doddercraft.registry.ModSounds;
import com.dodsleystudio.doddercraft.spell.registry.ModSpellAttachments;
import com.dodsleystudio.doddercraft.spell.registry.ModSpellEffects;
import com.dodsleystudio.doddercraft.spell.registry.ModSpellEntities;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;

@Mod(Doddercraft.MODID)
public class Doddercraft {
    public static final String MODID = "doddercraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Doddercraft(IEventBus modEventBus) {
        // Core content registries
        ModBlocks.register(modEventBus);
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
