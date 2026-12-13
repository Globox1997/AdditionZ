package net.additionz.util;

import net.additionz.AdditionMain;
import net.additionz.mixin.accessor.ItemFrameEntityAccess;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.world.WorldEvents;

public class ItemFrameUtil {

    public static void init() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!AdditionMain.CONFIG.item_frame_honeycomb_lock || player.isSpectator() || !(entity instanceof ItemFrameEntity itemFrameEntity)) {
                return ActionResult.PASS;
            }
            ItemStack stack = player.getStackInHand(hand);
            ItemFrameEntityAccess itemFrameAccess = (ItemFrameEntityAccess) itemFrameEntity;
            if (stack.isOf(Items.HONEYCOMB) && !itemFrameEntity.getHeldItemStack().isEmpty() && !itemFrameAccess.isFixed()) {
                if (!world.isClient()) {
                    itemFrameAccess.setFixed(true);
                    stack.decrementUnlessCreative(1, player);
                    world.syncWorldEvent(null, WorldEvents.BLOCK_WAXED, itemFrameEntity.getBlockPos(), 0);
                }
                return ActionResult.success(world.isClient());
            }
            if (stack.getItem() instanceof AxeItem && itemFrameAccess.isFixed()) {
                if (!world.isClient()) {
                    itemFrameAccess.setFixed(false);
                    stack.damage(1, player, LivingEntity.getSlotForHand(hand));
                    world.playSound(null, itemFrameEntity.getBlockPos(), SoundEvents.ITEM_AXE_WAX_OFF, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    world.syncWorldEvent(null, WorldEvents.WAX_REMOVED, itemFrameEntity.getBlockPos(), 0);
                }
                return ActionResult.success(world.isClient());
            }
            return ActionResult.PASS;
        });
    }
}
