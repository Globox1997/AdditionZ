package net.additionz.network.packet;

import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ChunkLoaderBlockPacket(BlockPos pos, boolean active, int burnTime, IntList chunkList, IntList existingForcedChunkIds) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ChunkLoaderBlockPacket> PACKET_ID = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("additionz", "chunk_loader_block_packet"));

    private static final StreamCodec<ByteBuf, IntArrayList> INT_LIST_CODEC = ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.collection(IntArrayList::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChunkLoaderBlockPacket> PACKET_CODEC = StreamCodec.ofMember((value, buf) -> {
        buf.writeBlockPos(value.pos);
        buf.writeBoolean(value.active);
        buf.writeInt(value.burnTime);
        INT_LIST_CODEC.encode(buf, new IntArrayList(value.chunkList));
        INT_LIST_CODEC.encode(buf, new IntArrayList(value.existingForcedChunkIds));
    }, buf -> new ChunkLoaderBlockPacket(buf.readBlockPos(), buf.readBoolean(), buf.readInt(), INT_LIST_CODEC.decode(buf), INT_LIST_CODEC.decode(buf)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }
}
