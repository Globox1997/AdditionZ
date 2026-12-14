package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Mixin(BottleItem.class)
public class GlassBottleItemMixin {

    @Inject(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/InteractionResult$Success;heldItemTransformedTo(Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/InteractionResult$Success;", ordinal = 1))
    private void useMixin(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
        if (user.isUnderWater() && user.getAirSupply() < user.getMaxAirSupply()) {
            user.setAirSupply(user.getAirSupply() + AdditionMain.CONFIG.botte_air_amount > user.getMaxAirSupply() ? user.getMaxAirSupply() : user.getAirSupply() + AdditionMain.CONFIG.botte_air_amount);
        }
    }
}
