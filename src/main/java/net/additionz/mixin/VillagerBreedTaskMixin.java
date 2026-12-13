package net.additionz.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import net.additionz.AdditionMain;
import net.additionz.access.VillagerAccess;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.VillagerMakeLove;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

@Mixin(VillagerMakeLove.class)
public class VillagerBreedTaskMixin {

    @Inject(method = "isBreedingPossible", at = @At(value = "INVOKE", target = "Ljava/util/Optional;isEmpty()Z"), locals = LocalCapture.CAPTURE_FAILSOFT, cancellable = true)
    private void isReadyToBreed(Villager villager, CallbackInfoReturnable<Boolean> info, Brain<Villager> brain, Optional<AgeableMob> optional) {
        if (AdditionMain.CONFIG.villager_gender && optional.isPresent() && ((VillagerAccess) villager).isMaleVillager() == ((VillagerAccess) optional.get()).isMaleVillager()) {
            Optional<AgeableMob> otherOptional = brain.getMemory(MemoryModuleType.BREED_TARGET).filter(passiveEntity -> {
                return passiveEntity.getType() == EntityTypes.VILLAGER && ((VillagerAccess) villager).isMaleVillager() != ((VillagerAccess) passiveEntity).isMaleVillager();
            });
            if (!otherOptional.isPresent()) {
                info.setReturnValue(false);
            }
            optional = otherOptional;
        }
    }

}
