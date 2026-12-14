package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.AdditionMain;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;

@Mixin(AbstractCubeMob.class)
public abstract class SlimeEntityMixin {

    @Shadow
    public abstract int getSize();

    @Inject(method = "dealDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/cubemob/AbstractCubeMob;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"))
    private void damageMixin(LivingEntity target, CallbackInfo info) {
        if ((Object) this instanceof MagmaCube && AdditionMain.CONFIG.magma_cube_fire_ticks > 0) {
            target.igniteForTicks(this.getSize() * AdditionMain.CONFIG.magma_cube_fire_ticks);
        }
    }
}
