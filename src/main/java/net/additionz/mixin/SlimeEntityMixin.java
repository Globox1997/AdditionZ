package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.AdditionMain;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.SlimeEntity;

@Mixin(SlimeEntity.class)
public abstract class SlimeEntityMixin {

    @Shadow
    public abstract int getSize();

    @Inject(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/mob/SlimeEntity;playSound(Lnet/minecraft/sound/SoundEvent;FF)V"))
    private void damageMixin(LivingEntity target, CallbackInfo info) {
        if ((Object) this instanceof MagmaCubeEntity && AdditionMain.CONFIG.magma_cube_fire_ticks > 0) {
            target.setOnFireForTicks(this.getSize() * AdditionMain.CONFIG.magma_cube_fire_ticks);
        }
    }
}
