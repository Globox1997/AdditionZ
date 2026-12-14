package net.additionz.mixin;

import org.jetbrains.annotations.Nullable;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;

@Mixin(BaseSpawner.class)
public class MobSpawnerLogicMixin {

    @Shadow
    private int spawnCount;

    @Unique
    private int totalSpawnCount = 0;
    @Unique
    private int deactivationTicks = 0;

    @Inject(method = "load", at = @At("TAIL"))
    private void readNbtMixin(@Nullable Level world, BlockPos pos, ValueInput nbt, CallbackInfo info) {
        this.totalSpawnCount = nbt.getIntOr("TotalSpawnCount", 0);
        this.deactivationTicks = nbt.getIntOr("DeactivationTicks", 0);
    }

    @Inject(method = "save", at = @At("TAIL"))
    private void writeNbtMixin(ValueOutput nbt, CallbackInfo info) {
        nbt.putInt("TotalSpawnCount", this.totalSpawnCount);
        nbt.putInt("DeactivationTicks", this.deactivationTicks);
    }

    @Inject(method = "serverTick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/BaseSpawner;spawnDelay:I", ordinal = 1))
    private void serverTickParticleMixin(ServerLevel world, BlockPos pos, CallbackInfo info) {
        if (this.deactivationTicks > 0 && world.getGameTime() % 3 == 0) {
            world.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.getX() + world.getRandom().nextFloat(), pos.getY() + world.getRandom().nextFloat(), pos.getZ() + world.getRandom().nextFloat(), 5,
                    0D, 0D, 0D, 0D);
        }
    }

    @Inject(method = "serverTick", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/level/BaseSpawner;getOrCreateNextSpawnData(Lnet/minecraft/world/level/Level;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/SpawnData;"), cancellable = true)
    private void serverTickMixin(ServerLevel world, BlockPos pos, CallbackInfo info) {
        if (this.deactivationTicks > 0) {
            info.cancel();
        }
    }

    @Inject(method = "serverTick", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/level/storage/ValueInput;read(Ljava/lang/String;Lcom/mojang/serialization/Codec;)Ljava/util/Optional;"))
    private void serverTickCountMixin(ServerLevel world, BlockPos pos, CallbackInfo info, @Local int i) {
        if (AdditionMain.CONFIG.max_spawner_count != 0 && i == (spawnCount - 1)) {
            this.totalSpawnCount++;
        }
    }

    @Inject(method = "serverTick", at = @At("HEAD"))
    private void serverTickDeactivationMixin(ServerLevel world, BlockPos pos, CallbackInfo info) {
        if (AdditionMain.CONFIG.spawner_tick_deactivation != 0 && this.deactivationTicks > 0) {
            this.deactivationTicks--;
            if (this.deactivationTicks == 0) {
                this.totalSpawnCount = 0;
            }
        }
    }

    @Inject(method = "serverTick", at = @At("TAIL"))
    private void serverTickTailMixin(ServerLevel world, BlockPos pos, CallbackInfo info) {
        if (AdditionMain.CONFIG.max_spawner_count != 0 && this.totalSpawnCount >= AdditionMain.CONFIG.max_spawner_count) {
            if (AdditionMain.CONFIG.spawner_tick_deactivation != 0) {
                this.deactivationTicks = AdditionMain.CONFIG.spawner_tick_deactivation;
            } else {
                world.destroyBlock(pos, true);
            }
        }
    }

}
