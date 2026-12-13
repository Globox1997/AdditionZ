package net.additionz.network.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ChunkLoaderPacket(BlockPos pos, int chunkId, boolean enableChunkLoading) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ChunkLoaderPacket> PACKET_ID = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("additionz", "chunk_loader_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChunkLoaderPacket> PACKET_CODEC = StreamCodec.ofMember((value, buf) -> {
        buf.writeBlockPos(value.pos);
        buf.writeInt(value.chunkId);
        buf.writeBoolean(value.enableChunkLoading);
    }, buf -> new ChunkLoaderPacket(buf.readBlockPos(), buf.readInt(), buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }
}
