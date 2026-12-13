package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Mixin(BottleItem.class)
public class GlassBottleItemMixin {

    @Inject(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/InteractionResultHolder;sidedSuccess(Ljava/lang/Object;Z)Lnet/minecraft/world/InteractionResultHolder;", ordinal = 1))
    private void useMixin(Level world, Player user, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> info) {
        if (user.isUnderWater() && user.getAirSupply() < user.getMaxAirSupply()) {
            user.setAirSupply(user.getAirSupply() + AdditionMain.CONFIG.botte_air_amount > user.getMaxAirSupply() ? user.getMaxAirSupply() : user.getAirSupply() + AdditionMain.CONFIG.botte_air_amount);
        }
    }
}
