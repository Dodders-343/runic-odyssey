package com.dodsleystudio.doddercraft;

import com.dodsleystudio.doddercraft.block.ModBlocks;
import com.dodsleystudio.doddercraft.entity.ModEntities;
import com.dodsleystudio.doddercraft.item.ModItems;
import com.dodsleystudio.doddercraft.menu.ModMenus;
import com.dodsleystudio.doddercraft.recipe.ModRecipeTypes;
import com.dodsleystudio.doddercraft.spell.ModAttachments;
import com.dodsleystudio.doddercraft.spell.ModEffects;
import com.dodsleystudio.doddercraft.spell.ModSpells;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(Doddercraft.MODID)
public class Doddercraft {
    public static final String MODID = "doddercraft";

    public Doddercraft(IEventBus modEventBus) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModEffects.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModRecipeTypes.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(ModDefaultComponents::modify);

        NeoForge.EVENT_BUS.addListener(ModCommands::register);

        ModSounds.SOUND_EVENTS.register(modEventBus);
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
            event.accept(ModItems.PLANT_GROWTH_RUNE);
            event.accept(ModItems.FIREBALL_RUNE);
            event.accept(ModItems.FLASH_FREEZE_RUNE);
            event.accept(ModItems.CALL_LIGHTNING_RUNE);
            event.accept(ModItems.NETHER_SHIFT_RUNE);
            event.accept(ModItems.ENDER_POCKET_RUNE);
            event.accept(ModItems.AQUAMORPH_RUNE);
            event.accept(ModItems.RAISE_WALL_RUNE);
            event.accept(ModItems.SIPHON_ESSENCE_RUNE);
        }
    }
}
