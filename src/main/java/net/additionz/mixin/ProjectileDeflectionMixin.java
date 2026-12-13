package net.additionz.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.util.ShieldUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;

@Mixin(Projectile.class)
public class ProjectileDeflectionMixin {

    @Inject(method = "deflect", at = @At("TAIL"))
    private void deflectMixin(ProjectileDeflection deflection, @Nullable Entity deflector, @Nullable Entity owner, boolean fromAttack, CallbackInfoReturnable<Boolean> info) {
        Projectile projectile = (Projectile) (Object) this;
        if (deflection == ShieldUtil.PARRY && deflector != null && !projectile.level().isClientSide()) {
            projectile.setOwner(deflector);
        }
    }
}
