package com.dodsleystudio.runicodyssey.network;

import com.dodsleystudio.runicodyssey.RunicOdyssey;
import com.dodsleystudio.runicodyssey.spell.sage_domain.size.MegamorphedAttackEvents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// Sent when a Megamorphed player swings at nothing, which only the client notices. It carries no data: the server
// works out where the swing reached from its own view of the player.
public record MegamorphSwingPacket() implements CustomPacketPayload {

    public static final MegamorphSwingPacket INSTANCE = new MegamorphSwingPacket();

    public static final Type<MegamorphSwingPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RunicOdyssey.MODID, "megamorph_swing"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MegamorphSwingPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MegamorphSwingPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player && player.isAlive() && !player.isSpectator()) {
                MegamorphedAttackEvents.strikeAtReach(player);
            }
        });
    }
}
