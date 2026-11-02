package com.dodsleystudio.runicodyssey.spell.registry;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.minecraft.world.entity.animal.SnowGolem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class ModEntityAttributes {

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModSpellEntities.SUMMONED_SNOW_GOLEM.get(), SnowGolem.createAttributes().build());
    }
}
