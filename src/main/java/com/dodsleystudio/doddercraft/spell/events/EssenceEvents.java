package com.dodsleystudio.doddercraft.spell.events;

import com.dodsleystudio.doddercraft.Doddercraft;
import com.dodsleystudio.doddercraft.spell.ModSpellAttachments;
import com.dodsleystudio.doddercraft.spell.data.EssenceData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = Doddercraft.MODID)
public class EssenceEvents {

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof LivingEntity livingEntity)) {
            return;
        }

        if (livingEntity.level().isClientSide()) {
            return;
        }

        if (livingEntity.hasData(ModSpellAttachments.ESSENCE_DATA)) {
            return;
        }

        EssenceData data =
                livingEntity.getData(ModSpellAttachments.ESSENCE_DATA);

        data.setEssence(getInitialEssence(livingEntity));
    }

    private static int getInitialEssence(LivingEntity entity) {

        if (entity instanceof Player) {
            return 0;
        }

        if (entity instanceof Monster) {
            return 3;
        }

        if (entity instanceof Animal) {
            return 1;
        }

        if (entity instanceof Villager) {
            return 5;
        }

        return 1;
    }
}
