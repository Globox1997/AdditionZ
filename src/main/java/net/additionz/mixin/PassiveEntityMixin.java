package net.additionz.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.additionz.AdditionMain;
import net.additionz.access.PassiveAgeAccess;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AgeableMob.class)
public abstract class PassiveEntityMixin extends PathfinderMob implements PassiveAgeAccess {

    @Shadow
    public abstract boolean isBaby();

    @Shadow
    protected abstract void defineSynchedData(SynchedEntityData.Builder builder);

    @Unique
    private static final EntityDataAccessor<Boolean> IMMATURE = SynchedEntityData.defineId(AgeableMob.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private int passiveAge = 0;

    @Unique
    private boolean gotDamaged = false;
    @Unique
    private long damageTime;

    public PassiveEntityMixin(EntityType<? extends PathfinderMob> entityType, Level world) {
        super(entityType, world);
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void initDataTrackerMixin(SynchedEntityData.Builder builder, CallbackInfo info) {
        builder.define(IMMATURE, false);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writeCustomDataToNbtMixin(ValueOutput nbt, CallbackInfo info) {
        nbt.putInt("PassiveAge", this.passiveAge);
        nbt.putBoolean("GotDamaged", this.gotDamaged);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readCustomDataFromNbtMixin(ValueInput nbt, CallbackInfo info) {
        this.passiveAge = nbt.getIntOr("PassiveAge", 0);
        this.entityData.set(IMMATURE, this.passiveAge < 0 && this.passiveAge > -AdditionMain.CONFIG.baby_grow_time);
        this.gotDamaged = nbt.getBooleanOr("GotDamaged", false);
    }

    @Inject(method = "setBaby", at = @At("HEAD"))
    private void setBabyMixin(boolean baby, CallbackInfo info) {
        if (baby) {
            this.passiveAge = -AdditionMain.CONFIG.baby_grow_time * 2;
        } else {
            this.passiveAge = 0;
            this.entityData.set(IMMATURE, false);
        }
    }

    @Inject(method = "finalizeSpawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/AgeableMob;setAge(I)V", shift = At.Shift.AFTER))
    private void initializeMixin(ServerLevelAccessor world, DifficultyInstance difficulty, EntitySpawnReason spawnReason, @Nullable SpawnGroupData entityData, CallbackInfoReturnable<SpawnGroupData> info) {
        this.passiveAge = -AdditionMain.CONFIG.baby_grow_time * 2;
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void tickMovementMixin(CallbackInfo info) {
        if (!this.level().isClientSide()) {

            if (this.passiveAge < 0 && AdditionMain.CONFIG.baby_grow_time != 0) {
                this.passiveAge += 1;

                if (this.passiveAge > -AdditionMain.CONFIG.baby_grow_time && !this.getEntityData().get(IMMATURE)) {
                    this.getEntityData().set(IMMATURE, true);
                }
                if (this.passiveAge == 0) {
                    this.getEntityData().set(IMMATURE, false);
                }
            }
            if (AdditionMain.CONFIG.heal_passive_entity_over_time_ticks > 0) {
                if ((this.level().getGameTime() - this.damageTime) % AdditionMain.CONFIG.heal_passive_entity_over_time_ticks == 0)
                    if (this.getMaxHealth() > this.getHealth() && this.gotDamaged) {
                        this.heal(2f);
                    } else if (this.gotDamaged) {
                        this.gotDamaged = false;
                    }
                if (!this.gotDamaged && this.level().getGameTime() % 20 == 0 && this.getLastHurtByMob() != null) {
                    this.damageTime = this.level().getGameTime();
                    this.gotDamaged = true;
                }
            }
        }
    }

    @ModifyReturnValue(method = "getBabyStartAge", at = @At("RETURN"))
    private int setBabyMixin(int original) {
        return AdditionMain.CONFIG.baby_grow_time != 0 ? (-AdditionMain.CONFIG.baby_grow_time) : original;
    }

    @Override
    public boolean isImmature() {
        if (this.level().isClientSide()) {
            return this.entityData.get(IMMATURE);
        } else {
            return this.passiveAge < 0 && this.passiveAge > -AdditionMain.CONFIG.baby_grow_time;
        }
    }
}
