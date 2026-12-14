package net.additionz.block.screen;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Lists;

import net.additionz.AdditionMain;
import net.additionz.block.entity.ChunkLoaderEntity;
import net.additionz.network.packet.ChunkLoaderBlockPacket;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ChunkLoaderScreenHandler extends AbstractContainerMenu {

    private final ContainerLevelAccess context;
    private final Container inventory;
    private ChunkLoaderEntity chunkLoaderEntity = null;
    private List<Integer> existingForcedChunkIds;

    public ChunkLoaderScreenHandler(int syncId, Inventory playerInventory, ChunkLoaderBlockPacket buf) {
        this(syncId, playerInventory, new SimpleContainer(6), ContainerLevelAccess.NULL);
        this.chunkLoaderEntity = (ChunkLoaderEntity) playerInventory.player.level().getBlockEntity(buf.pos());
        this.chunkLoaderEntity.setActive(buf.active());
        this.chunkLoaderEntity.setBurnTime(buf.burnTime());
        this.chunkLoaderEntity.getChunkList().clear();
        this.chunkLoaderEntity.getChunkList().addAll(buf.chunkList());
        this.existingForcedChunkIds = Lists.newArrayList(buf.existingForcedChunkIds());
    }

    public ChunkLoaderScreenHandler(int syncId, Inventory playerInventory, Container inventory, ContainerLevelAccess context) {
        super(AdditionMain.CHUNK_LOADER_SCREEN_HANDLER, syncId);
        this.context = context;
        this.inventory = inventory;
        this.context.execute((world, pos) -> {
            this.chunkLoaderEntity = (ChunkLoaderEntity) world.getBlockEntity(pos);
        });

        this.addSlot(new Slot(this.inventory, 0, 116, 31) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.AMETHYST_SHARD);
            }

        });
        int i;
        for (i = 1; i < this.inventory.getContainerSize(); i++) {
            final int slotId = i;
            this.addSlot(new Slot(this.inventory, i, 62 + i * 18, 53) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    switch (slotId) {
                    case 1:
                        return stack.is(Items.IRON_BLOCK);
                    case 2:
                        return chunkLoaderEntity.getMaxChunksLoaded() == 1 && stack.is(Items.GOLD_BLOCK);
                    case 3:
                        return chunkLoaderEntity.getMaxChunksLoaded() == 3 && stack.is(Items.DIAMOND_BLOCK);
                    case 4:
                        return chunkLoaderEntity.getMaxChunksLoaded() == 5 && stack.is(Items.EMERALD_BLOCK);
                    case 5:
                        return chunkLoaderEntity.getMaxChunksLoaded() == 7 && stack.is(Items.NETHERITE_BLOCK);
                    default:
                        return false;
                    }
                }

                @Override
                public boolean mayPickup(Player playerEntity) {
                    if (slotId < 5 && !this.container.getItem(slotId + 1).isEmpty()) {
                        return false;
                    }
                    return true;
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }

            });
        }
        for (i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return this.inventory.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = (Slot) this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            if (index >= 0 && index < 6) {
                if (!this.moveItemStackTo(itemStack2, 6, 42, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= 6 && index < 42) {
                if (itemStack.is(Items.AMETHYST_SHARD) && !this.moveItemStackTo(itemStack2, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
                // if (itemStack.isOf(Items.IRON_BLOCK)) {
                // if (!this.insertItem(itemStack2, 1, 6, false)) {
                // return ItemStack.EMPTY;
                // }
                // } else if (itemStack.isOf(Items.GOLD_BLOCK)) {
                // // if (itemStack.getItem() instanceof Gem && !this.insertGem(itemStack2, 2, 8)) {
                // // return ItemStack.EMPTY;
                // // }
                // }
            }
            if (itemStack2.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
            if (itemStack2.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, itemStack2);
        }
        return itemStack;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.inventory.stopOpen(player);
    }

    public Container getInventory() {
        return this.inventory;
    }

    public ChunkLoaderEntity getChunkLoaderEntity() {
        return this.chunkLoaderEntity;
    }

    @Nullable
    public List<Integer> getExistingForcedChunkIds() {
        return this.existingForcedChunkIds;
    }

}
