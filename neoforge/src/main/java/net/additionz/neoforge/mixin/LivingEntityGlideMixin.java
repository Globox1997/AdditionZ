package net.additionz.neoforge.mixin;

import net.additionz.AdditionMain;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityGlideMixin {

    @Inject(method = "canGlide(Z)Z", at = @At("HEAD"), cancellable = true)
    private void canGlideMixin(boolean isNeoForgeConnection, CallbackInfoReturnable<Boolean> info) {
        if (AdditionMain.CONFIG.disable_elytra_underwater && ((LivingEntity) (Object) this).isUnderWater()) {
            info.setReturnValue(false);
        }
    }

}
