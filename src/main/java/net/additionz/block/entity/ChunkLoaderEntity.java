package net.additionz.block.entity;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.additionz.AdditionMain;
import net.additionz.block.screen.ChunkLoaderScreenHandler;
import net.additionz.network.packet.ChunkLoaderBlockPacket;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ChunkLoaderEntity extends BlockEntity implements Container, ExtendedMenuProvider<ChunkLoaderBlockPacket> {

    private UUID owner = null;
    private NonNullList<ItemStack> inventory = NonNullList.withSize(6, ItemStack.EMPTY);
    private boolean active = false;
    private int burnTime = 0;
    private List<Integer> chunkList = new ArrayList<Integer>();

    public ChunkLoaderEntity(BlockPos pos, BlockState state) {
        super(AdditionMain.CHUNK_LOADER_ENTITY, pos, state);
    }

    public static void clientTick(Level world, BlockPos pos, BlockState state, ChunkLoaderEntity blockEntity) {
        if (AdditionMain.CONFIG.chunk_loader) {
            blockEntity.tick();
        }
    }

    public static void serverTick(Level world, BlockPos pos, BlockState state, ChunkLoaderEntity blockEntity) {
        if (AdditionMain.CONFIG.chunk_loader) {
            blockEntity.tick();
        }
    }

    private void tick() {
        if (this.active) {
            if (this.burnTime > 0) {
                if (this.getMaxChunksLoaded() <= 0) {
                    this.active = false;
                    this.updateChunks(false);
                    this.syncChanges();
                    return;
                } else if (this.getMaxChunksLoaded() < this.getChunkList().size()) {
                    int chunkId = this.getChunkList().remove(this.getChunkList().size() - 1);
                    if (!this.level.isClientSide()) {
                        updateChunkLoaderChunk((ServerLevel) level, worldPosition, chunkId, false);
                    }
                    this.syncChanges();
                }
                if (!this.chunkList.isEmpty()) {
                    this.burnTime--;
                    if (this.burnTime == 0 && !this.inventory.get(0).isEmpty()) {
                        this.burnTime = AdditionMain.CONFIG.chunk_loader_fuel_time;
                        if (!this.level.isClientSide()) {
                            this.removeItem(0, 1);
                        }
                    }
                    if (!this.level.isClientSide()) {
                        setChanged(this.level, this.worldPosition, this.getBlockState());
                    }
                }
            } else {
                this.active = false;
                this.updateChunks(false);
                this.syncChanges();
            }
        } else if (this.burnTime > 0) {
            if (!this.chunkList.isEmpty()) {
                this.active = true;
                this.updateChunks(true);
                this.syncChanges();
            } else if (this.getMaxChunksLoaded() > 0) {
                this.active = true;
                this.addChunk(4);
                if (!this.level.isClientSide()) {
                    updateChunkLoaderChunk((ServerLevel) level, worldPosition, 4, true);
                }
                this.syncChanges();
            }
        } else if (!this.inventory.get(0).isEmpty()) {
            this.burnTime = AdditionMain.CONFIG.chunk_loader_fuel_time;
            if (!this.level.isClientSide()) {
                this.removeItem(0, 1);
            }
        }
    }

    private void updateChunks(boolean enableChunkLoading) {
        if (!this.level.isClientSide()) {
            for (int i = 0; i < this.chunkList.size(); i++) {
                updateChunkLoaderChunk((ServerLevel) level, worldPosition, this.chunkList.get(i), enableChunkLoading);
            }
        }
    }

    private void syncChanges() {
        if (this.level != null && !this.level.isClientSide()) {
            this.setChanged();
        }
    }

    @Override
    public void loadAdditional(ValueInput nbt) {
        super.loadAdditional(nbt);
        this.owner = nbt.read("Owner", UUIDUtil.CODEC).orElse(null);
        this.inventory = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(nbt, this.inventory);
        this.active = nbt.getBooleanOr("Active", false);
        this.burnTime = nbt.getIntOr("BurnTime", 0);
        this.chunkList = Arrays.stream(nbt.getIntArray("ChunkList").orElse(new int[0])).boxed().collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public void saveAdditional(ValueOutput nbt) {
        super.saveAdditional(nbt);
        if (this.owner != null) {
            nbt.store("Owner", UUIDUtil.CODEC, this.owner);
        }
        ContainerHelper.saveAllItems(nbt, this.inventory);
        nbt.putBoolean("Active", this.active);
        nbt.putInt("BurnTime", this.burnTime);
        nbt.putIntArray("ChunkList", this.chunkList.stream().mapToInt(Integer::intValue).toArray());
    }

    @Override
    public CompoundTag getUpdateTag(Provider registryLookup) {
        return this.saveWithoutMetadata(registryLookup);
    }

    @Nullable
    public UUID getOwner() {
        return this.owner;
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
        this.syncChanges();
    }

    public boolean canAccess(Player player) {
        return player.canUseGameMasterBlocks() || this.owner == null || this.owner.equals(player.getUUID());
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player playerEntity) {
        return new ChunkLoaderScreenHandler(syncId, playerInventory, this, ContainerLevelAccess.create(level, worldPosition));
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.chunk_loader");
    }

    @Override
    public void clearContent() {
        this.inventory.clear();
    }

    @Override
    public int getContainerSize() {
        return this.inventory.size();
    }

    @Override
    public boolean isEmpty() {
        return this.inventory.stream().allMatch(ItemStack::isEmpty);
    }

    public boolean isUpgradeEmpty() {
        for (int i = 1; i < 6; i++) {
            if (!this.inventory.get(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Nullable
    public ItemStack getUpgradeStack() {
        for (int i = 5; i > 0; i--) {
            if (!this.inventory.get(i).isEmpty()) {
                return this.inventory.get(i);
            }
        }
        return null;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.inventory.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack itemStack = ContainerHelper.removeItem(this.inventory, slot, amount);
        this.setChanged();
        return itemStack;
    }

    @Override
    public void setChanged() {
        level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_INVISIBLE);
        super.setChanged();
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.inventory, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.inventory.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public ChunkLoaderBlockPacket getScreenOpeningData(ServerPlayer player) {
        List<Integer> existingForcedChunkIds = new ArrayList<Integer>();
        for (int i = 0; i < 9; i++) {
            ChunkPos chunkPos = getChunkLoaderChunkPos(worldPosition, i);
            if (isChunkForceLoaded(player.level(), chunkPos) && !isChunkLoadedByChunkLoader(this, chunkPos)) {
                existingForcedChunkIds.add(i);
            }
        }
        return new ChunkLoaderBlockPacket(this.getBlockPos(), this.active, this.burnTime, new IntArrayList(this.chunkList), new IntArrayList(existingForcedChunkIds));
    }

    public int getMaxChunksLoaded() {
        int chunks = 0;
        if (!this.isUpgradeEmpty()) {
            for (int i = 1; i < this.inventory.size(); i++) {
                if (!this.inventory.get(i).isEmpty()) {
                    chunks = 1 + (i - 1) * 2;
                } else {
                    break;
                }
            }
        }
        return chunks;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getBurnTime() {
        return this.burnTime;
    }

    public void setBurnTime(int burnTime) {
        this.burnTime = burnTime;
    }

    public List<Integer> getChunkList() {
        return this.chunkList;
    }

    public void addChunk(int chunkId) {
        if (!this.chunkList.contains(chunkId)) {
            this.chunkList.add(chunkId);
            this.syncChanges();
        }
    }

    public void removeChunk(int chunkId) {
        if (this.chunkList.remove((Object) chunkId)) {
            this.syncChanges();
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level instanceof ServerLevel serverWorld && this.isActive()) {
            for (int i = 0; i < this.getChunkList().size(); i++) {
                updateChunkLoaderChunk(serverWorld, pos, this.getChunkList().get(i), false);
            }
        }
        super.preRemoveSideEffects(pos, state);
    }

    public static void updateChunkLoaderChunk(ServerLevel serverWorld, BlockPos chunkLoaderBlockPos, int chunkId, boolean enableChunkLoading) {
        ChunkPos chunkPos = getChunkLoaderChunkPos(chunkLoaderBlockPos, chunkId);
        serverWorld.setChunkForced(chunkPos.x(), chunkPos.z(), enableChunkLoading);
    }

    public static ChunkPos getChunkLoaderChunkPos(BlockPos chunkLoaderBlockPos, int chunkId) {
        ChunkPos centerChunkpos = ChunkPos.containing(chunkLoaderBlockPos);
        int x = centerChunkpos.x();
        int z = centerChunkpos.z();
        switch (chunkId) {
        case 0:
            x -= 1;
            z -= 1;
            break;
        case 1:
            z -= 1;
            break;
        case 2:
            x += 1;
            z -= 1;
            break;
        case 3:
            x -= 1;
            break;
        case 4:
            break;
        case 5:
            x += 1;
            break;
        case 6:
            x -= 1;
            z += 1;
            break;
        case 7:
            z += 1;
            break;
        case 8:
            x += 1;
            z += 1;
            break;
        default:
            break;
        }
        return new ChunkPos(x, z);
    }

    public static boolean isChunkLoadedByChunkLoader(ChunkLoaderEntity chunkLoaderEntity, ChunkPos chunkPos) {
        boolean containsChunk = false;
        for (Integer integer : chunkLoaderEntity.getChunkList()) {
            if (chunkPos.equals(getChunkLoaderChunkPos(chunkLoaderEntity.getBlockPos(), integer))) {
                containsChunk = true;
                break;
            }
        }
        return containsChunk;
    }

    public static boolean isChunkForceLoaded(ServerLevel world, ChunkPos chunkPos) {
        boolean forceLoaded = false;
        if (world.getForceLoadedChunks().contains(chunkPos.pack())) {
            return true;
        }
        return forceLoaded;
    }

}
