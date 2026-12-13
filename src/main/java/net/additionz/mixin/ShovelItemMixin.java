package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

@Mixin(ShovelItem.class)
public class ShovelItemMixin {

    // Could redirect world.getBlockState(blockPos.up()).isAir() but inject makes it compatible
    @Inject(method = "useOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;isAir()Z"), cancellable = true, locals = LocalCapture.CAPTURE_FAILSOFT)
    private void useOnBlockMixin(UseOnContext context, CallbackInfoReturnable<InteractionResult> info, Level world, BlockPos blockPos, BlockState blockState, Player playerEntity,
            BlockState blockState2, BlockState blockState3) {
        if (AdditionMain.CONFIG.path_block_under_gates && world.getBlockState(blockPos.above()).getBlock() instanceof FenceGateBlock) {
            world.playSound(playerEntity, blockPos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0f, 1.0f);
            if (!world.isClientSide()) {
                blockState3 = blockState2;
                world.setBlock(blockPos, blockState3, Block.UPDATE_ALL | Block.UPDATE_IMMEDIATE);
                world.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(playerEntity, blockState3));
                if (playerEntity != null)
                    context.getItemInHand().hurtAndBreak(1, playerEntity, LivingEntity.getSlotForHand(context.getHand()));
            }
            info.setReturnValue(InteractionResult.sidedSuccess(world.isClientSide));
        }
    }
}
