package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin extends Block {

    public FarmlandBlockMixin(Properties settings) {
        super(settings);
    }

    @Inject(method = "fallOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/FarmlandBlock;turnToBaseBlock(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"), cancellable = true)
    private void onLandedUponMixin(Level world, BlockState state, BlockPos pos, Entity entity, double fallDistance, CallbackInfo info) {
        if (AdditionMain.CONFIG.feather_falling_trample && ((LivingEntity) entity).getItemBySlot(EquipmentSlot.FEET).getEnchantments().keySet().stream()
                .anyMatch(entry -> entry.is(Enchantments.FEATHER_FALLING.identifier()))) {
            super.fallOn(world, state, pos, entity, fallDistance);
            info.cancel();
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (AdditionMain.CONFIG.shovel_undo_farmland && player.getItemInHand(hand).is(ItemTags.SHOVELS)) {
            if (world.getBlockState(pos.above()).isAir() && !FarmlandBlockMixin.shouldMaintainFarmland(world, pos)) {
                world.playSound(player, pos, SoundEvents.SHOVEL_FLATTEN.value(), SoundSource.BLOCKS, 1.0f, 1.0f);
                if (!world.isClientSide()) {
                    ((FarmlandBlock) (Object) this).turnToBaseBlock(player, state, world, pos);
                    player.getItemInHand(hand).hurtAndBreak(1, player, hand.asEquipmentSlot());
                }
                return InteractionResult.SUCCESS;
            }
        }
        return super.useItemOn(stack, state, world, pos, player, hand, hit);
    }

    @Shadow
    private static boolean shouldMaintainFarmland(BlockGetter world, BlockPos pos) {
        return false;
    }
}
