package com.dodsleystudio.runicodyssey.network;

import com.dodsleystudio.runicodyssey.RunicOdyssey;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record PortalWobblePacket(float intensity) implements CustomPacketPayload {

    public static final Type<PortalWobblePacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "portal_wobble"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortalWobblePacket> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT, PortalWobblePacket::intensity,
                    PortalWobblePacket::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(PortalWobblePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer player = mc.player;
            if (player == null) return;

            player.oSpinningEffectIntensity = player.spinningEffectIntensity;
            player.spinningEffectIntensity = Mth.clamp(packet.intensity(), 0.0F, 1.0F);
        });
    }
}