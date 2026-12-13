package net.additionz.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.util.ShieldUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ProjectileDeflection;
import net.minecraft.entity.projectile.ProjectileEntity;

@Mixin(ProjectileEntity.class)
public class ProjectileDeflectionMixin {

    @Inject(method = "deflect", at = @At("TAIL"))
    private void deflectMixin(ProjectileDeflection deflection, @Nullable Entity deflector, @Nullable Entity owner, boolean fromAttack, CallbackInfoReturnable<Boolean> info) {
        ProjectileEntity projectile = (ProjectileEntity) (Object) this;
        if (deflection == ShieldUtil.PARRY && deflector != null && !projectile.getWorld().isClient()) {
            projectile.setOwner(deflector);
        }
    }
}
