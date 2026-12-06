package com.dodsleystudio.runicodyssey.network;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = RunicOdyssey.MODID)
public class ModNetworking {

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToClient(
                PortalWobblePacket.TYPE,
                PortalWobblePacket.STREAM_CODEC,
                PortalWobblePacket::handle
        );

        registrar.playToClient(
                OreVisionPacket.TYPE,
                OreVisionPacket.STREAM_CODEC,
                OreVisionPacket::handle
        );

        registrar.playToServer(
                MegamorphSwingPacket.TYPE,
                MegamorphSwingPacket.STREAM_CODEC,
                MegamorphSwingPacket::handle
        );
    }
}