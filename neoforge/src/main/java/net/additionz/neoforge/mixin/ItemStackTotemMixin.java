package net.additionz.neoforge.mixin;

import net.additionz.AdditionMain;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public class ItemStackTotemMixin {

    @Inject(method = "applyDamage(ILnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"), cancellable = true)
    private void damage(int newDamage, @Nullable LivingEntity entity, Consumer<ItemStack> breakCallback, CallbackInfo info) {
        if (entity instanceof Player player && AdditionMain.tryUseTotemOfNonBreaking(player, (ItemStack) (Object) this)) {
            info.cancel();
        }
    }

}
