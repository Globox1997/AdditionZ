package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

@Mixin(DoorBlock.class)
public class DoorBlockMixin {

    @Inject(method = "onUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)Z", shift = At.Shift.AFTER))
    private void onUseMixin(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit, CallbackInfoReturnable<ActionResult> info) {
        if (!player.isSneaking()) {
            updatePartnerDoor(world, pos, world.getBlockState(pos));
        }
    }

    @Inject(method = "neighborUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)Z", shift = At.Shift.AFTER))
    private void neighborUpdateMixin(BlockState state, World world, BlockPos pos, Block sourceBlock, BlockPos sourcePos, boolean notify, CallbackInfo info) {
        updatePartnerDoor(world, pos, world.getBlockState(pos));
    }

    @Unique
    private static void updatePartnerDoor(World world, BlockPos pos, BlockState state) {
        if (!AdditionMain.CONFIG.double_doors || !(state.getBlock() instanceof DoorBlock)) {
            return;
        }
        Direction facing = state.get(DoorBlock.FACING);
        BlockPos partnerPos = pos.offset(state.get(DoorBlock.HINGE) == DoorHinge.LEFT ? facing.rotateYClockwise() : facing.rotateYCounterclockwise());
        BlockState partnerState = world.getBlockState(partnerPos);
        if (partnerState.isOf(state.getBlock()) && partnerState.get(DoorBlock.FACING) == facing && partnerState.get(DoorBlock.HINGE) != state.get(DoorBlock.HINGE)
                && partnerState.get(DoorBlock.HALF) == state.get(DoorBlock.HALF) && partnerState.get(DoorBlock.OPEN) != state.get(DoorBlock.OPEN)) {
            world.setBlockState(partnerPos, partnerState.with(DoorBlock.OPEN, state.get(DoorBlock.OPEN)), Block.NOTIFY_LISTENERS | Block.REDRAW_ON_MAIN_THREAD);
        }
    }
}
