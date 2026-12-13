package net.additionz.network.packet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ExperiencePacket(int amount) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ExperiencePacket> PACKET_ID = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("additionz", "experience_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ExperiencePacket> PACKET_CODEC = StreamCodec.ofMember((value, buf) -> {
        buf.writeInt(value.amount);
    }, buf -> new ExperiencePacket(buf.readInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }

}
