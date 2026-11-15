package net.additionz.network.packet;

import net.additionz.AdditionMain;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;

public record EmptyToChestsPacket() implements CustomPayload {

    public static final CustomPayload.Id<EmptyToChestsPacket> PACKET_ID = new CustomPayload.Id<>(AdditionMain.identifierOf("empty_to_chests_packet"));

    public static final PacketCodec<RegistryByteBuf, EmptyToChestsPacket> PACKET_CODEC = PacketCodec.of((value, buf) -> {
    }, buf -> new EmptyToChestsPacket());

    @Override
    public Id<? extends CustomPayload> getId() {
        return PACKET_ID;
    }

}
