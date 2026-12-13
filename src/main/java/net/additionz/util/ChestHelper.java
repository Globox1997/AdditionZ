package net.additionz.util;

import net.additionz.AdditionMain;
import net.additionz.mixin.accessor.LockableContainerBlockEntityAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ChestHelper {

    public static List<Container> getEmptyToChestsInventories(ServerPlayer player) {
        int range = Mth.clamp(AdditionMain.CONFIG.emptyToChestsRange, 0, 32);
        ServerLevel world = player.serverLevel();
        BlockPos playerPos = player.blockPosition();
        List<BlockEntity> blockEntities = new ArrayList<>();

        for (int chunkX = SectionPos.blockToSectionCoord(playerPos.getX() - range); chunkX <= SectionPos.blockToSectionCoord(playerPos.getX() + range); chunkX++) {
            for (int chunkZ = SectionPos.blockToSectionCoord(playerPos.getZ() - range); chunkZ <= SectionPos.blockToSectionCoord(playerPos.getZ() + range); chunkZ++) {
                LevelChunk chunk = world.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    BlockPos pos = blockEntity.getBlockPos();
                    if (Math.abs(pos.getX() - playerPos.getX()) > range || Math.abs(pos.getY() - playerPos.getY()) > range || Math.abs(pos.getZ() - playerPos.getZ()) > range) {
                        continue;
                    }
                    if (canEmptyInto(player, world, blockEntity)) {
                        blockEntities.add(blockEntity);
                    }
                }
            }
        }
        blockEntities.sort(Comparator.comparingDouble(blockEntity -> blockEntity.getBlockPos().distSqr(playerPos)));

        List<Container> inventoryList = new ArrayList<>();
        for (BlockEntity blockEntity : blockEntities) {
            inventoryList.add((Container) blockEntity);
        }
        return inventoryList;
    }

    private static boolean canEmptyInto(ServerPlayer player, ServerLevel world, BlockEntity blockEntity) {
        if (!(blockEntity instanceof Container) || blockEntity.isRemoved() || !blockEntity.getBlockState().is(AdditionMain.EMPTY_TO_CHESTS)) {
            return false;
        }
        if (blockEntity instanceof RandomizableContainerBlockEntity lootableContainerBlockEntity && lootableContainerBlockEntity.getLootTable() != null) {
            return false;
        }
        if (blockEntity instanceof BaseContainerBlockEntity lockableContainerBlockEntity
                && !((LockableContainerBlockEntityAccess) lockableContainerBlockEntity).getLock().unlocksWith(player.getMainHandItem())) {
            return false;
        }
        return world.mayInteract(player, blockEntity.getBlockPos());
    }

    public static void insertStack(Container inventory, ItemStack stack) {
        boolean changed = false;
        for (int slot = 0; slot < inventory.getContainerSize() && !stack.isEmpty(); slot++) {
            ItemStack slotStack = inventory.getItem(slot);
            if (!slotStack.isEmpty() && ItemStack.isSameItemSameComponents(slotStack, stack) && canInsert(inventory, slot, stack)) {
                int movedCount = Math.min(inventory.getMaxStackSize(slotStack) - slotStack.getCount(), stack.getCount());
                if (movedCount > 0) {
                    slotStack.grow(movedCount);
                    stack.shrink(movedCount);
                    changed = true;
                }
            }
        }
        for (int slot = 0; slot < inventory.getContainerSize() && !stack.isEmpty(); slot++) {
            if (inventory.getItem(slot).isEmpty() && canInsert(inventory, slot, stack)) {
                inventory.setItem(slot, stack.split(inventory.getMaxStackSize(stack)));
                changed = true;
            }
        }
        if (changed) {
            inventory.setChanged();
        }
    }

    private static boolean canInsert(Container inventory, int slot, ItemStack stack) {
        return inventory.canPlaceItem(slot, stack) && !(inventory instanceof WorldlyContainer sidedInventory && !sidedInventory.canPlaceItemThroughFace(slot, stack, null));
    }

}
