package net.additionz.util;

import net.additionz.AdditionMain;
import net.additionz.misc.FletchingScreenHandler;
import net.fabricmc.fabric.api.event.player.BlockEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.Blocks;

public class FletchingUtil {

    private static final Component SCREEN_TITLE = Component.translatable("container.fletching");

    public static void init() {
        BlockEvents.USE_WITHOUT_ITEM.register((state, world, pos, player, hit) -> {
            if (!AdditionMain.CONFIG.fletching_table_use || !state.is(Blocks.FLETCHING_TABLE)) {
                return null;
            }
            if (!world.isClientSide()) {
                player.openMenu(new SimpleMenuProvider((syncId, inventory, playerEntity) -> new FletchingScreenHandler(syncId, inventory, ContainerLevelAccess.create(world, pos)), SCREEN_TITLE));
            }
            return InteractionResult.SUCCESS;
        });
    }
}
