package net.additionz.mixin;

import net.additionz.AdditionMain;
import net.additionz.util.ExperienceUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Animal.class)
public abstract class AnimalEntityMixin extends AgeableMob {

    public AnimalEntityMixin(EntityType<? extends AgeableMob> entityType, Level world) {
        super(entityType, world);
    }

    @Inject(method = "getBaseExperienceReward", at = @At("RETURN"), cancellable = true)
    private void getXpToDropMixin(CallbackInfoReturnable<Integer> info) {
        if (AdditionMain.ENTITY_EXPERIENCE_MAP.containsKey(this.getType())) {
            info.setReturnValue(AdditionMain.ENTITY_EXPERIENCE_MAP.get(this.getType()));
        }
    }

    @Inject(method = "finalizeSpawnChildFromBreeding(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/animal/Animal;Lnet/minecraft/world/entity/AgeableMob;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"), cancellable = true)
    private void breedMixin(ServerLevel world, Animal other, AgeableMob baby, CallbackInfo info) {
        ExperienceUtil.breedingHelper(baby, info);
    }

}
