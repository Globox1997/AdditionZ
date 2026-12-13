package net.additionz.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import net.additionz.AdditionMain;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

@Mixin(Creeper.class)
public abstract class CreeperEntityMixin extends Monster {

    @Shadow
    @Mutable
    @Final
    private static EntityDataAccessor<Boolean> DATA_IS_POWERED;
    @Shadow
    private int explosionRadius;

    public CreeperEntityMixin(EntityType<? extends Monster> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, SpawnGroupData entityData) {
        if (AdditionMain.CONFIG.charged_creeper_spawn_chance > 0.001F && world.getRandom().nextFloat() <= AdditionMain.CONFIG.charged_creeper_spawn_chance) {
            this.entityData.set(DATA_IS_POWERED, true);
        }
        return super.finalizeSpawn(world, difficulty, spawnReason, entityData);
    }

    @Inject(method = "explodeCreeper", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;DDDFLnet/minecraft/world/level/Level$ExplosionInteraction;)Lnet/minecraft/world/level/Explosion;"), cancellable = true, locals = LocalCapture.CAPTURE_FAILSOFT)
    private void explode(CallbackInfo info, float f) {
        if (AdditionMain.CONFIG.creeper_on_fire && this.isOnFire()) {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), (float) this.explosionRadius * f, true, Level.ExplosionInteraction.MOB);
            this.discard();
            this.spawnLingeringCloud();
            info.cancel();
        }
    }

    @Shadow
    private void spawnLingeringCloud() {
    }

}
