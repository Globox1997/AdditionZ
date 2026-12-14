package net.additionz.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;

@Mixin(LookAtPlayerGoal.class)
public class LookAtEntityGoalMixin {

    @Shadow
    @Nullable
    protected Entity lookAt;

    @Inject(method = "canUse", at = @At(value = "RETURN", ordinal = 1), cancellable = true)
    private void canStartMixin(CallbackInfoReturnable<Boolean> info) {
        if (this.lookAt != null && AdditionMain.CONFIG.not_look_at_invisible && this.lookAt instanceof LivingEntity livingEntity && livingEntity.hasEffect(MobEffects.INVISIBILITY))
            info.setReturnValue(false);
    }
}
