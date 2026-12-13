package net.additionz.network.packet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record TotemPacket() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TotemPacket> PACKET_ID = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("additionz", "totem_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TotemPacket> PACKET_CODEC = StreamCodec.ofMember((value, buf) -> {
    }, buf -> new TotemPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }

}
