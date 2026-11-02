package com.dodsleystudio.runicodyssey.network;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.client.ClientOreVision;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record OreVisionPacket(List<BlockPos> positions, int durationTicks) implements CustomPacketPayload {
    public static final Type<OreVisionPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "ore_vision"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OreVisionPacket> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()), OreVisionPacket::positions,
                    ByteBufCodecs.VAR_INT, OreVisionPacket::durationTicks,
                    OreVisionPacket::new
            );

    public static void handle(OreVisionPacket payload, IPayloadContext context) {
        ClientOreVision.show(payload.positions(), payload.durationTicks());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}