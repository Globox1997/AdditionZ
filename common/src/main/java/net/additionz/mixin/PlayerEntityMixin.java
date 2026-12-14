package net.additionz.mixin;

import net.additionz.platform.Services;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.additionz.access.ElytraAccess;
import net.additionz.network.packet.ElytraPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@Mixin(Player.class)
public abstract class PlayerEntityMixin extends LivingEntity implements ElytraAccess {

    @Unique
    private int disabledElytraTimer = 0;

    public PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, Level world) {
        super(entityType, world);
    }

    @Inject(method = "tryToStartFallFlying", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;startFallFlying()V"), cancellable = true)
    private void checkFallFlyingMixin(CallbackInfoReturnable<Boolean> info) {
        if (this.disabledElytraTimer > 0) {
            info.setReturnValue(false);
        }
    }

    @Inject(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;removeEntitiesOnShoulder()V"))
    private void damageElytraDisablingMixin(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        if (AdditionMain.CONFIG.disable_elytra_on_damage_time > 0) {
            this.disabledElytraTimer = AdditionMain.CONFIG.disable_elytra_on_damage_time;
            Services.network().sendToPlayer((ServerPlayer) (Object) this, new ElytraPacket(AdditionMain.CONFIG.disable_elytra_on_damage_time));
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void tickMixin(CallbackInfo info) {
        if (this.disabledElytraTimer > 0) {
            this.disabledElytraTimer--;
        }
    }

    @Override
    public void setElytraDisablingTime(int ticks) {
        this.disabledElytraTimer = ticks;
    }
}
