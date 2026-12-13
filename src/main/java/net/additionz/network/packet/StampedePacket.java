package net.additionz.network.packet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record StampedePacket(int entityId, int enchantmentLevel, boolean offhand) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StampedePacket> PACKET_ID = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("additionz", "stampede_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StampedePacket> PACKET_CODEC = StreamCodec.ofMember((value, buf) -> {
        buf.writeInt(value.entityId);
        buf.writeInt(value.enchantmentLevel);
        buf.writeBoolean(value.offhand);
    }, buf -> new StampedePacket(buf.readInt(), buf.readInt(), buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }

}
