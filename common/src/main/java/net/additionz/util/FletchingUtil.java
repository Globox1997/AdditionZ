package net.additionz.util;

import net.additionz.AdditionMain;
import net.additionz.misc.FletchingScreenHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class FletchingUtil {

    private static final Component SCREEN_TITLE = Component.translatable("container.fletching");

    @Nullable
    public static InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player) {
        if (!AdditionMain.CONFIG.fletching_table_use || !state.is(Blocks.FLETCHING_TABLE)) {
            return null;
        }
        if (!world.isClientSide()) {
            player.openMenu(new SimpleMenuProvider((syncId, inventory, playerEntity) -> new FletchingScreenHandler(syncId, inventory, ContainerLevelAccess.create(world, pos)), SCREEN_TITLE));
        }
        return InteractionResult.SUCCESS;
    }
}
