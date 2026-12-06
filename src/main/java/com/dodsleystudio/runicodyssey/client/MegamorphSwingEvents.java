package com.dodsleystudio.runicodyssey.client;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.network.MegamorphSwingPacket;
import com.dodsleystudio.runicodyssey.spell.registry.ModSpellEffects;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = RunicOdyssey.MODID, value = Dist.CLIENT)
public class MegamorphSwingEvents {

    // A swing that hits no creature or block only happens on the client, so the server is told about it
    @SubscribeEvent
    public static void onSwingAtNothing(PlayerInteractEvent.LeftClickEmpty event) {
        if (event.getEntity().hasEffect(ModSpellEffects.MEGAMORPHED)) {
            PacketDistributor.sendToServer(MegamorphSwingPacket.INSTANCE);
        }
    }
}
