package com.dodsleystudio.doddercraft;

import com.dodsleystudio.doddercraft.entity.ModEntities;
import com.dodsleystudio.doddercraft.item.ModItems;
import com.dodsleystudio.doddercraft.spell.ModAttachments;
import com.dodsleystudio.doddercraft.spell.ModEffects;
import com.dodsleystudio.doddercraft.spell.ModSpells;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

@Mod(Doddercraft.MODID)
public class Doddercraft {
    public static final String MODID = "doddercraft";

    public Doddercraft(IEventBus modEventBus) {
        ModItems.register(modEventBus);
        ModAttachments.register(modEventBus);
        ModEffects.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModEntities.register(modEventBus);
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(ModDefaultComponents::modify);
        ModSpells.bootstrap();
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.WAND);
            event.accept(ModItems.PLANT_GROWTH_RUNE);
            event.accept(ModItems.CALL_LIGHTNING_RUNE);
            event.accept(ModItems.FIREBALL_RUNE);
            event.accept(ModItems.NETHER_SHIFT_RUNE);
            event.accept(ModItems.ENDER_POCKET_RUNE);
            event.accept(ModItems.AQUAMORPH_RUNE);
            event.accept(ModItems.RAISE_WALL_RUNE);
        }
    }
}
