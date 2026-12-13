package net.additionz.network.packet;

import net.additionz.AdditionMain;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record EmptyToChestsPacket() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<EmptyToChestsPacket> PACKET_ID = new CustomPacketPayload.Type<>(AdditionMain.identifierOf("empty_to_chests_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EmptyToChestsPacket> PACKET_CODEC = StreamCodec.ofMember((value, buf) -> {
    }, buf -> new EmptyToChestsPacket());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }

}
