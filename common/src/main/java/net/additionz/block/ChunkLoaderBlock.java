package net.additionz.block;

import net.additionz.network.packet.ChunkLoaderBlockPacket;
import net.additionz.platform.Services;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import net.additionz.AdditionMain;
import net.additionz.block.entity.ChunkLoaderEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ChunkLoaderBlock extends BaseEntityBlock {

    public ChunkLoaderBlock(Properties settings) {
        super(settings);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChunkLoaderEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.level().getBlockEntity(pos) != null && player.level().getBlockEntity(pos) instanceof ChunkLoaderEntity chunkLoaderEntity) {
            if (chunkLoaderEntity.canAccess(player)) {
                if (!world.isClientSide()) {
                    ChunkPos chunkPos = ChunkPos.containing(pos);
                    if (((ServerLevel) world).getForceLoadedChunks().contains(chunkPos.pack())) {
                        if (chunkLoaderEntity.getChunkList().size() <= 0 || !ChunkLoaderEntity.isChunkLoadedByChunkLoader(chunkLoaderEntity, chunkPos)) {
                            player.sendOverlayMessage(Component.translatable("block.additionz.chunk_loader.message"));
                            return InteractionResult.FAIL;
                        }
                    }
                    Services.menu().openMenu((ServerPlayer) player, chunkLoaderEntity, ChunkLoaderBlockPacket.PACKET_CODEC, chunkLoaderEntity.getScreenOpeningData((ServerPlayer) player));
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.useWithoutItem(state, world, pos, player, hit);
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        super.setPlacedBy(world, pos, state, placer, itemStack);
        if (!world.isClientSide() && placer instanceof Player playerEntity && world.getBlockEntity(pos) instanceof ChunkLoaderEntity chunkLoaderEntity) {
            chunkLoaderEntity.setOwner(playerEntity.getUUID());
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel world, BlockPos pos, boolean moved) {
        Containers.updateNeighboursAfterDestroy(state, world, pos);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, AdditionMain.CHUNK_LOADER_ENTITY, world.isClientSide() ? ChunkLoaderEntity::clientTick : ChunkLoaderEntity::serverTick);
    }

}
