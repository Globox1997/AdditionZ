package net.additionz.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat.Status;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(AbstractBoat.class)
public abstract class BoatEntityMixin extends Entity {

    @Shadow
    private float landFriction;

    public BoatEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Inject(method = "checkFallDamage", at = @At("HEAD"))
    protected void fallMixin(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition, CallbackInfo info) {
        if (!this.level().isClientSide() && onGround && this.fallDistance > 4.0f && AdditionMain.CONFIG.boat_fall_damage_nerf && this.isVehicle()) {
            List<Entity> passengers = this.getPassengers();
            if (!passengers.isEmpty()) {
                for (int i = 0; i < passengers.size(); i++) {
                    if (passengers.get(i) instanceof LivingEntity) {
                        passengers.get(i).causeFallDamage(fallDistance, 1.0f, this.damageSources().fall());
                    }
                }
            }
        }
    }

    @Inject(method = "getStatus", at = @At(value = "RETURN", ordinal = 2))
    private void checkLocationMixin(CallbackInfoReturnable<Status> info) {
        if (AdditionMain.CONFIG.boat_fall_damage_nerf) {
            this.landFriction = 0.6f;
        }
    }

}
