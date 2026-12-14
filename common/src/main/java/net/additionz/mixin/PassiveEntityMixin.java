package net.additionz.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.additionz.AdditionMain;
import net.additionz.access.PassiveAgeAccess;
import net.additionz.network.packet.EntityFlagPacket;
import net.additionz.platform.Services;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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

    @Unique
    private boolean immature = false;

    @Unique
    private int passiveAge = 0;

    @Unique
    private boolean gotDamaged = false;
    @Unique
    private long damageTime;

    public PassiveEntityMixin(EntityType<? extends PathfinderMob> entityType, Level world) {
        super(entityType, world);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writeCustomDataToNbtMixin(ValueOutput nbt, CallbackInfo info) {
        nbt.putInt("PassiveAge", this.passiveAge);
        nbt.putBoolean("GotDamaged", this.gotDamaged);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readCustomDataFromNbtMixin(ValueInput nbt, CallbackInfo info) {
        this.passiveAge = nbt.getIntOr("PassiveAge", 0);
        this.setImmature(this.passiveAge < 0 && this.passiveAge > -AdditionMain.CONFIG.baby_grow_time);
        this.gotDamaged = nbt.getBooleanOr("GotDamaged", false);
    }

    @Inject(method = "setBaby", at = @At("HEAD"))
    private void setBabyMixin(boolean baby, CallbackInfo info) {
        if (baby) {
            this.passiveAge = -AdditionMain.CONFIG.baby_grow_time * 2;
        } else {
            this.passiveAge = 0;
            this.setImmature(false);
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

                if (this.passiveAge > -AdditionMain.CONFIG.baby_grow_time && !this.immature) {
                    this.setImmature(true);
                }
                if (this.passiveAge == 0) {
                    this.setImmature(false);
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
            return this.immature;
        } else {
            return this.passiveAge < 0 && this.passiveAge > -AdditionMain.CONFIG.baby_grow_time;
        }
    }

    @Override
    public void setImmature(boolean immature) {
        if (this.immature != immature) {
            this.immature = immature;
            if (!this.level().isClientSide()) {
                Services.network().sendToTracking(this, new EntityFlagPacket(this.getId(), EntityFlagPacket.IMMATURE, immature));
            }
        }
    }
}
