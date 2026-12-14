package net.additionz.util;

import net.additionz.AdditionMain;
import net.additionz.mixin.accessor.ItemFrameEntityAccess;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class ItemFrameUtil {

    public static InteractionResult useEntity(Player player, Level world, InteractionHand hand, Entity entity) {
        if (!AdditionMain.CONFIG.item_frame_honeycomb_lock || player.isSpectator() || !(entity instanceof ItemFrame itemFrameEntity)) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        ItemFrameEntityAccess itemFrameAccess = (ItemFrameEntityAccess) itemFrameEntity;
        if (stack.is(Items.HONEYCOMB) && !itemFrameEntity.getItem().isEmpty() && !itemFrameAccess.isFixed()) {
            if (!world.isClientSide()) {
                itemFrameAccess.setFixed(true);
                stack.consume(1, player);
                world.levelEvent(null, LevelEvent.PARTICLES_WAX_ON, itemFrameEntity.blockPosition(), 0);
                world.playSound(null, itemFrameEntity.blockPosition(), SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ItemTags.AXES) && itemFrameAccess.isFixed()) {
            if (!world.isClientSide()) {
                itemFrameAccess.setFixed(false);
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                world.playSound(null, itemFrameEntity.blockPosition(), SoundEvents.AXE_WAX_OFF.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
                world.levelEvent(null, LevelEvent.PARTICLES_WAX_OFF, itemFrameEntity.blockPosition(), 0);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
