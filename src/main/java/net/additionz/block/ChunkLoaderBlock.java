package net.additionz.block;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.additionz.AdditionMain;
import net.additionz.block.entity.ChunkLoaderEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ForcedChunksSavedData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ChunkLoaderBlock extends BaseEntityBlock {

    public static final MapCodec<ChunkLoaderBlock> CODEC = ChunkLoaderBlock.simpleCodec(ChunkLoaderBlock::new);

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
                    ForcedChunksSavedData forcedChunkState = ((ServerLevel) world).getDataStorage().get(ForcedChunksSavedData.factory(), "chunks");
                    ChunkPos chunkPos = new ChunkPos(pos);
                    if (forcedChunkState != null && forcedChunkState.getChunks().contains(chunkPos.toLong())) {
                        if (chunkLoaderEntity.getChunkList().size() <= 0 || !ChunkLoaderEntity.isChunkLoadedByChunkLoader(chunkLoaderEntity, chunkPos)) {
                            player.displayClientMessage(Component.translatable("block.additionz.chunk_loader.message"), true);
                            return InteractionResult.FAIL;
                        }
                    }
                    player.openMenu(state.getMenuProvider(world, pos));
                }
                return InteractionResult.sidedSuccess(world.isClientSide());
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
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
        if (state.hasBlockEntity() && !state.is(newState.getBlock()) && world instanceof ServerLevel serverWorld && world.getBlockEntity(pos) instanceof ChunkLoaderEntity chunkLoaderEntity) {
            if (chunkLoaderEntity.isActive()) {
                for (int i = 0; i < chunkLoaderEntity.getChunkList().size(); i++) {
                    ChunkLoaderEntity.updateChunkLoaderChunk(serverWorld, pos, chunkLoaderEntity.getChunkList().get(i), false);
                }
            }
            if (chunkLoaderEntity instanceof Container) {
                Containers.dropContents(world, pos, (Container) chunkLoaderEntity);
                world.updateNeighbourForOutputSignal(pos, this);
            }
        }
        super.onRemove(state, world, pos, newState, moved);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, AdditionMain.CHUNK_LOADER_ENTITY, world.isClientSide() ? ChunkLoaderEntity::clientTick : ChunkLoaderEntity::serverTick);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

}
