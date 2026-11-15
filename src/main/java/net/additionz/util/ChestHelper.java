package net.additionz.util;

import net.additionz.AdditionMain;
import net.additionz.mixin.accessor.LockableContainerBlockEntityAccess;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.WorldChunk;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ChestHelper {

    public static List<Inventory> getEmptyToChestsInventories(ServerPlayerEntity player) {
        int range = MathHelper.clamp(AdditionMain.CONFIG.emptyToChestsRange, 0, 32);
        ServerWorld world = player.getServerWorld();
        BlockPos playerPos = player.getBlockPos();
        List<BlockEntity> blockEntities = new ArrayList<>();

        for (int chunkX = ChunkSectionPos.getSectionCoord(playerPos.getX() - range); chunkX <= ChunkSectionPos.getSectionCoord(playerPos.getX() + range); chunkX++) {
            for (int chunkZ = ChunkSectionPos.getSectionCoord(playerPos.getZ() - range); chunkZ <= ChunkSectionPos.getSectionCoord(playerPos.getZ() + range); chunkZ++) {
                WorldChunk chunk = world.getChunkManager().getWorldChunk(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    BlockPos pos = blockEntity.getPos();
                    if (Math.abs(pos.getX() - playerPos.getX()) > range || Math.abs(pos.getY() - playerPos.getY()) > range || Math.abs(pos.getZ() - playerPos.getZ()) > range) {
                        continue;
                    }
                    if (canEmptyInto(player, world, blockEntity)) {
                        blockEntities.add(blockEntity);
                    }
                }
            }
        }
        blockEntities.sort(Comparator.comparingDouble(blockEntity -> blockEntity.getPos().getSquaredDistance(playerPos)));

        List<Inventory> inventoryList = new ArrayList<>();
        for (BlockEntity blockEntity : blockEntities) {
            inventoryList.add((Inventory) blockEntity);
        }
        return inventoryList;
    }

    private static boolean canEmptyInto(ServerPlayerEntity player, ServerWorld world, BlockEntity blockEntity) {
        if (!(blockEntity instanceof Inventory) || blockEntity.isRemoved() || !blockEntity.getCachedState().isIn(AdditionMain.EMPTY_TO_CHESTS)) {
            return false;
        }
        if (blockEntity instanceof LootableContainerBlockEntity lootableContainerBlockEntity && lootableContainerBlockEntity.getLootTable() != null) {
            return false;
        }
        if (blockEntity instanceof LockableContainerBlockEntity lockableContainerBlockEntity
                && !((LockableContainerBlockEntityAccess) lockableContainerBlockEntity).getLock().canOpen(player.getMainHandStack())) {
            return false;
        }
        return world.canPlayerModifyAt(player, blockEntity.getPos());
    }

    public static void insertStack(Inventory inventory, ItemStack stack) {
        boolean changed = false;
        for (int slot = 0; slot < inventory.size() && !stack.isEmpty(); slot++) {
            ItemStack slotStack = inventory.getStack(slot);
            if (!slotStack.isEmpty() && ItemStack.areItemsAndComponentsEqual(slotStack, stack) && canInsert(inventory, slot, stack)) {
                int movedCount = Math.min(inventory.getMaxCount(slotStack) - slotStack.getCount(), stack.getCount());
                if (movedCount > 0) {
                    slotStack.increment(movedCount);
                    stack.decrement(movedCount);
                    changed = true;
                }
            }
        }
        for (int slot = 0; slot < inventory.size() && !stack.isEmpty(); slot++) {
            if (inventory.getStack(slot).isEmpty() && canInsert(inventory, slot, stack)) {
                inventory.setStack(slot, stack.split(inventory.getMaxCount(stack)));
                changed = true;
            }
        }
        if (changed) {
            inventory.markDirty();
        }
    }

    private static boolean canInsert(Inventory inventory, int slot, ItemStack stack) {
        return inventory.isValid(slot, stack) && !(inventory instanceof SidedInventory sidedInventory && !sidedInventory.canInsert(slot, stack, null));
    }

}
