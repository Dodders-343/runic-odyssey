package com.dodsleystudio.doddercraft;

import com.dodsleystudio.doddercraft.item.ModItems;
import com.dodsleystudio.doddercraft.spell.ModSpells;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

public class ModDefaultComponents {
    public static void modify(ModifyDefaultComponentsEvent event) {
        event.modify(ModItems.PLANTGROWTHSCROLL.get(), builder -> builder
                .set(ModDataComponents.SPELL.get(), ModSpells.PLANT_GROWTH)
                .set(ModDataComponents.CONSUME_ON_CAST.get(), true)
                .set(ModDataComponents.COST_OVERRIDE.get(), 0));
    }
}