package net.additionz.network.packet;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record EntityFlagPacket(int entityId, int flag, boolean value) implements CustomPacketPayload {

    public static final int IMMATURE = 0;
    public static final int MALE = 1;

    public static final CustomPacketPayload.Type<EntityFlagPacket> PACKET_ID = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("additionz", "entity_flag_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EntityFlagPacket> PACKET_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, EntityFlagPacket::entityId, ByteBufCodecs.VAR_INT,
            EntityFlagPacket::flag, ByteBufCodecs.BOOL, EntityFlagPacket::value, EntityFlagPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }
}
