package net.additionz.util;

import net.additionz.AdditionMain;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LadderBlock;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.event.GameEvent;

public class LadderUtil {

    public static void init() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (!AdditionMain.CONFIG.ladder_placing || player.isSpectator() || player.isSneaking() || !stack.isOf(Items.LADDER)) {
                return ActionResult.PASS;
            }
            BlockState clickedState = world.getBlockState(hitResult.getBlockPos());
            if (!clickedState.isOf(Blocks.LADDER)) {
                return ActionResult.PASS;
            }
            Direction facing = clickedState.get(LadderBlock.FACING);
            BlockPos.Mutable mutable = hitResult.getBlockPos().mutableCopy().move(Direction.DOWN);
            while (!world.isOutOfHeightLimit(mutable) && world.getBlockState(mutable).isOf(Blocks.LADDER) && world.getBlockState(mutable).get(LadderBlock.FACING) == facing) {
                mutable.move(Direction.DOWN);
            }
            BlockPos pos = mutable.toImmutable();
            if (world.isOutOfHeightLimit(pos) || !world.getBlockState(pos).isReplaceable() || !world.canPlayerModifyAt(player, pos)) {
                return ActionResult.PASS;
            }
            BlockState ladderState = Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, facing).with(LadderBlock.WATERLOGGED, world.getFluidState(pos).getFluid() == Fluids.WATER);
            if (!ladderState.canPlaceAt(world, pos)) {
                return ActionResult.PASS;
            }
            if (!world.isClient()) {
                world.setBlockState(pos, ladderState);
                BlockSoundGroup soundGroup = ladderState.getSoundGroup();
                world.playSound(null, pos, soundGroup.getPlaceSound(), SoundCategory.BLOCKS, (soundGroup.getVolume() + 1.0F) / 2.0F, soundGroup.getPitch() * 0.8F);
                world.emitGameEvent(player, GameEvent.BLOCK_PLACE, pos);
                player.incrementStat(Stats.USED.getOrCreateStat(Items.LADDER));
                stack.decrementUnlessCreative(1, player);
            }
            return ActionResult.success(world.isClient());
        });
    }
}
