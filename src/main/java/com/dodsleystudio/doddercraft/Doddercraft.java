package com.dodsleystudio.doddercraft;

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
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(ModDefaultComponents::modify);
        ModSpells.bootstrap();
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.SPELLSTICK);
            event.accept(ModItems.PLANTGROWTHSCROLL);
            event.accept(ModItems.FIREBALLSCROLL);
            event.accept(ModItems.NETHERSHIFTSCROLL);
            event.accept(ModItems.ENDERPOCKETSCROLL);
        }
    }
}
