package net.additionz.util;

import net.additionz.AdditionMain;
import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

public class ShovelUtil {

    public static void init() {
        ItemEvents.USE_ON.register(context -> {
            if (!AdditionMain.CONFIG.path_block_under_gates || !context.getItemInHand().is(ItemTags.SHOVELS) || context.getClickedFace() == Direction.DOWN) {
                return null;
            }
            Level world = context.getLevel();
            BlockPos blockPos = context.getClickedPos();
            if (!world.getBlockState(blockPos).is(BlockTags.TURNS_INTO_DIRT_PATH) || !(world.getBlockState(blockPos.above()).getBlock() instanceof FenceGateBlock)) {
                return null;
            }
            Player playerEntity = context.getPlayer();
            world.playSound(playerEntity, blockPos, SoundEvents.SHOVEL_FLATTEN.value(), SoundSource.BLOCKS, 1.0f, 1.0f);
            if (!world.isClientSide()) {
                BlockState pathState = Blocks.DIRT_PATH.defaultBlockState();
                world.setBlock(blockPos, pathState, Block.UPDATE_ALL | Block.UPDATE_IMMEDIATE);
                world.gameEvent(GameEvent.BLOCK_CHANGE, blockPos, GameEvent.Context.of(playerEntity, pathState));
                if (playerEntity != null) {
                    context.getItemInHand().hurtAndBreak(1, playerEntity, context.getHand().asEquipmentSlot());
                }
            }
            return InteractionResult.SUCCESS;
        });
    }
}
