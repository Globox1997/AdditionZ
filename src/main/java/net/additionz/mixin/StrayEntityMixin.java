package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.skeleton.Stray;

@Mixin(Mob.class)
public abstract class StrayEntityMixin {

    @Inject(method = "isSunBurnTick", at = @At("HEAD"), cancellable = true)
    private void isSunBurnTickMixin(CallbackInfoReturnable<Boolean> info) {
        if ((Object) this instanceof Stray stray && !AdditionMain.CONFIG.strays_affected_by_daylight && stray.level().getBiome(stray.blockPosition()).value().getBaseTemperature() <= 0.4f) {
            info.setReturnValue(false);
        }
    }

}
