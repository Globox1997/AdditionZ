package net.additionz.network.packet;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ChunkLoaderBlockPacket(BlockPos pos, boolean active, int burnTime, IntList chunkList, IntList existingForcedChunkIds) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ChunkLoaderBlockPacket> PACKET_ID = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("additionz", "chunk_loader_block_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChunkLoaderBlockPacket> PACKET_CODEC = StreamCodec.ofMember((value, buf) -> {
        buf.writeBlockPos(value.pos);
        buf.writeBoolean(value.active);
        buf.writeInt(value.burnTime);
        buf.writeIntIdList(value.chunkList);
        buf.writeIntIdList(value.existingForcedChunkIds);
    }, buf -> new ChunkLoaderBlockPacket(buf.readBlockPos(), buf.readBoolean(), buf.readInt(), buf.readIntIdList(), buf.readIntIdList()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }
}
