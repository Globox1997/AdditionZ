package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@Mixin(ItemStack.class)
public abstract class TridentItemMixin {

    @Inject(method = "isValidRepairItem", at = @At("HEAD"), cancellable = true)
    private void isValidRepairItemMixin(ItemStack repairItem, CallbackInfoReturnable<Boolean> info) {
        if (AdditionMain.CONFIG.repair_trident && ((ItemStack) (Object) this).is(Items.TRIDENT) && repairItem.is(Items.PRISMARINE_SHARD)) {
            info.setReturnValue(true);
        }
    }

}
