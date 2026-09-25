package com.dodsleystudio.doddercraft;

import com.dodsleystudio.doddercraft.advancements.ModCriteriaTriggers;
import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.command.ModCommands;
import com.dodsleystudio.doddercraft.spell.ModSpellEntities;
import com.dodsleystudio.doddercraft.item.ModDefaultComponents;
import com.dodsleystudio.doddercraft.item.ModItems;
import com.dodsleystudio.doddercraft.loot.ModLootModifiers;
import com.dodsleystudio.doddercraft.menu.ModMenus;
import com.dodsleystudio.doddercraft.recipe.ModRecipeTypes;
import com.dodsleystudio.doddercraft.spell.ModSpellAttachments;
import com.dodsleystudio.doddercraft.spell.ModSpellEffects;
import com.dodsleystudio.doddercraft.spell.ModSpells;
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

        // Bootstrap / static init
        ModSpells.bootstrap();
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModItems.RUNIC_ENGRAVER);
        }

        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.BLANK_SAGE_RUNE);
            event.accept(ModItems.BLANK_FLAME_RUNE);
            event.accept(ModItems.BLANK_FROST_RUNE);
            event.accept(ModItems.BLANK_STORM_RUNE);
            event.accept(ModItems.BLANK_VOID_RUNE);
            event.accept(ModItems.BLANK_TIDE_RUNE);
            event.accept(ModItems.BLANK_STONE_RUNE);
            event.accept(ModItems.BLANK_SCULK_RUNE);
        }

        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.WAND);

            event.accept(ModItems.MEDITATION_RUNE);
            event.accept(ModItems.PLANT_GROWTH_RUNE);

            event.accept(ModItems.FIREBALL_RUNE);
            event.accept(ModItems.LAVA_BUBBLE_RUNE);

            event.accept(ModItems.FLASH_FREEZE_RUNE);
            event.accept(ModItems.FREEZING_SPHERE_RUNE);

            event.accept(ModItems.CALL_LIGHTNING_RUNE);
            event.accept(ModItems.WINDWALK_RUNE);

            event.accept(ModItems.NETHER_SHIFT_RUNE);
            event.accept(ModItems.ENDER_POCKET_RUNE);

            event.accept(ModItems.AQUAMORPH_RUNE);
            event.accept(ModItems.WATER_BUBBLE_RUNE);

            event.accept(ModItems.RAISE_WALL_RUNE);
            event.accept(ModItems.TUNNEL_BORE_RUNE);

            event.accept(ModItems.SIPHON_ESSENCE_RUNE);
            event.accept(ModItems.BLINDNESS_RUNE);
        }
    }
}
