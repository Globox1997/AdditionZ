package net.additionz.fabric.mixin;

import net.additionz.AdditionMain;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public class ItemStackTotemMixin {

    @Inject(method = "applyDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"), cancellable = true)
    private void damage(int newDamage, @Nullable ServerPlayer player, Consumer<ItemStack> breakCallback, CallbackInfo info) {
        if (player != null && AdditionMain.tryUseTotemOfNonBreaking(player, (ItemStack) (Object) this)) {
            info.cancel();
        }
    }

}
