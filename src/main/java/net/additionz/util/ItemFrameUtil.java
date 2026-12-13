package net.additionz.util;

import net.additionz.AdditionMain;
import net.additionz.mixin.accessor.ItemFrameEntityAccess;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LevelEvent;

public class ItemFrameUtil {

    public static void init() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!AdditionMain.CONFIG.item_frame_honeycomb_lock || player.isSpectator() || !(entity instanceof ItemFrame itemFrameEntity)) {
                return InteractionResult.PASS;
            }
            ItemStack stack = player.getItemInHand(hand);
            ItemFrameEntityAccess itemFrameAccess = (ItemFrameEntityAccess) itemFrameEntity;
            if (stack.is(Items.HONEYCOMB) && !itemFrameEntity.getItem().isEmpty() && !itemFrameAccess.isFixed()) {
                if (!world.isClientSide()) {
                    itemFrameAccess.setFixed(true);
                    stack.consume(1, player);
                    world.levelEvent(null, LevelEvent.PARTICLES_AND_SOUND_WAX_ON, itemFrameEntity.blockPosition(), 0);
                }
                return InteractionResult.sidedSuccess(world.isClientSide());
            }
            if (stack.getItem() instanceof AxeItem && itemFrameAccess.isFixed()) {
                if (!world.isClientSide()) {
                    itemFrameAccess.setFixed(false);
                    stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                    world.playSound(null, itemFrameEntity.blockPosition(), SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
                    world.levelEvent(null, LevelEvent.PARTICLES_WAX_OFF, itemFrameEntity.blockPosition(), 0);
                }
                return InteractionResult.sidedSuccess(world.isClientSide());
            }
            return InteractionResult.PASS;
        });
    }
}
