package net.additionz.util;

import net.additionz.AdditionMain;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;

public class LadderUtil {

    public static void init() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!AdditionMain.CONFIG.ladder_placing || player.isSpectator() || player.isShiftKeyDown() || !stack.is(Items.LADDER)) {
                return InteractionResult.PASS;
            }
            BlockState clickedState = world.getBlockState(hitResult.getBlockPos());
            if (!clickedState.is(Blocks.LADDER)) {
                return InteractionResult.PASS;
            }
            Direction facing = clickedState.getValue(LadderBlock.FACING);
            BlockPos.MutableBlockPos mutable = hitResult.getBlockPos().mutable().move(Direction.DOWN);
            while (!world.isOutsideBuildHeight(mutable) && world.getBlockState(mutable).is(Blocks.LADDER) && world.getBlockState(mutable).getValue(LadderBlock.FACING) == facing) {
                mutable.move(Direction.DOWN);
            }
            BlockPos pos = mutable.immutable();
            if (world.isOutsideBuildHeight(pos) || !world.getBlockState(pos).canBeReplaced() || !world.mayInteract(player, pos)) {
                return InteractionResult.PASS;
            }
            BlockState ladderState = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, facing).setValue(LadderBlock.WATERLOGGED, world.getFluidState(pos).getType() == Fluids.WATER);
            if (!ladderState.canSurvive(world, pos)) {
                return InteractionResult.PASS;
            }
            if (!world.isClientSide()) {
                world.setBlockAndUpdate(pos, ladderState);
                SoundType soundGroup = ladderState.getSoundType();
                world.playSound(null, pos, soundGroup.getPlaceSound(), SoundSource.BLOCKS, (soundGroup.getVolume() + 1.0F) / 2.0F, soundGroup.getPitch() * 0.8F);
                world.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
                player.awardStat(Stats.ITEM_USED.get(Items.LADDER));
                stack.consume(1, player);
            }
            return InteractionResult.sidedSuccess(world.isClientSide());
        });
    }
}
