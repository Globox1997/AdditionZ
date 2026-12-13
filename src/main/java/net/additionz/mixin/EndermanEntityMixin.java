package net.additionz.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Mixin(EnderMan.class)
public abstract class EndermanEntityMixin extends Monster {

    @Nullable
    @Unique
    private Vec3 oldPos;

    public EndermanEntityMixin(EntityType<? extends Monster> entityType, Level world) {
        super(entityType, world);
    }

    @Inject(method = "teleport(DDD)Z", at = @At("TAIL"), locals = LocalCapture.CAPTURE_FAILSOFT)
    private void teleportToMixin(double x, double y, double z, CallbackInfoReturnable<Boolean> info, BlockPos.MutableBlockPos mutable, BlockState blockState) {

        if (info.getReturnValue() && oldPos != null && AdditionMain.CONFIG.enderman_particles) {
            Vec3 newPos = new Vec3(mutable.getX(), mutable.getY(), mutable.getZ());

            for (int i = 0; i < (int) oldPos.distanceTo(newPos) * 10; i++) {

                double delta = 0.0D + (double) i / ((int) oldPos.distanceTo(newPos) * 28);
                Vec3 vec3d = oldPos.lerp(newPos, delta);

                // System.out.println(MathHelper.clamp(vec3d.distanceTo(newPos) / oldPos.distanceTo(newPos) * world.random.nextGaussian(), -1.0D, 1.0D));

                double maxDistance = Math.pow(vec3d.distanceTo(newPos) / oldPos.distanceTo(newPos), 5);// MathHelper.square(vec3d.distanceTo(newPos) / oldPos.distanceTo(newPos));
                // System.out
                // .println(MathHelper.clamp(maxDistance * world.random.nextGaussian() * this.getHeight() / 2.0D, -maxDistance * this.getHeight() / 2.0D, maxDistance * this.getHeight() / 2.0D));
                double particleX = vec3d.x + Mth.clamp(maxDistance * this.level().getRandom().nextGaussian() * this.getBbWidth() / 2.0D, -maxDistance * this.getBbWidth() / 2.0D,
                        maxDistance * this.getBbWidth() / 2.0D);
                double particleY = vec3d.y + Mth.clamp(maxDistance * this.level().getRandom().nextGaussian() * this.getBbHeight() / 2.0D, -maxDistance * this.getBbHeight() / 2.2D,
                        maxDistance * this.getBbHeight() / 2.1D);
                // - this.getHeight() / 2.0D + random.nextDouble() * this.getHeight();
                double particleZ = vec3d.z + Mth.clamp(maxDistance * this.level().getRandom().nextGaussian() * this.getBbWidth() / 2.0D, -maxDistance * this.getBbWidth() / 2.0D,
                        maxDistance * this.getBbWidth() / 2.0D);

                ((ServerLevel) this.level()).sendParticles(ParticleTypes.PORTAL, particleX, particleY, particleZ, 0, 0.0D, 0.0D, 0.0D, 0.1F);
                // ((ServerWorld) this.world).spawnParticles(ParticleTypes.FLAME, vec3d.x, vec3d.y, vec3d.z, 0, 0.0D, 0.0D, 0.0D, 0.01F);
            }
        }
    }

    @Inject(method = "teleport(DDD)Z", at = @At("HEAD"))
    private void teleportToMixinSecond(double x, double y, double z, CallbackInfoReturnable<Boolean> info) {
        oldPos = new Vec3(this.getX(), this.getY(0.5D), this.getZ());
    }

}
