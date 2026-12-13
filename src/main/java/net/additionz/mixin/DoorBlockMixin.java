package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.BlockHitResult;

@Mixin(DoorBlock.class)
public class DoorBlockMixin {

    @Inject(method = "useWithoutItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", shift = At.Shift.AFTER))
    private void onUseMixin(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> info) {
        if (!player.isShiftKeyDown()) {
            updatePartnerDoor(world, pos, world.getBlockState(pos));
        }
    }

    @Inject(method = "neighborChanged", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", shift = At.Shift.AFTER))
    private void neighborUpdateMixin(BlockState state, Level world, BlockPos pos, Block sourceBlock, @Nullable Orientation orientation, boolean movedByPiston, CallbackInfo info) {
        updatePartnerDoor(world, pos, world.getBlockState(pos));
    }

    @Unique
    private static void updatePartnerDoor(Level world, BlockPos pos, BlockState state) {
        if (!AdditionMain.CONFIG.double_doors || !(state.getBlock() instanceof DoorBlock)) {
            return;
        }
        Direction facing = state.getValue(DoorBlock.FACING);
        BlockPos partnerPos = pos.relative(state.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT ? facing.getClockWise() : facing.getCounterClockWise());
        BlockState partnerState = world.getBlockState(partnerPos);
        if (partnerState.is(state.getBlock()) && partnerState.getValue(DoorBlock.FACING) == facing && partnerState.getValue(DoorBlock.HINGE) != state.getValue(DoorBlock.HINGE)
                && partnerState.getValue(DoorBlock.HALF) == state.getValue(DoorBlock.HALF) && partnerState.getValue(DoorBlock.OPEN) != state.getValue(DoorBlock.OPEN)) {
            world.setBlock(partnerPos, partnerState.setValue(DoorBlock.OPEN, state.getValue(DoorBlock.OPEN)), Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
        }
    }
}
