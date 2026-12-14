package net.additionz.mixin.compat;

import com.li64.tide.registries.entities.misc.fishing.TideFishingHook;
import com.llamalad7.mixinextras.sugar.Local;
import net.additionz.AdditionMain;
import net.levelz.entity.LevelExperienceOrbEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TideFishingHook.class)
public class TideFishingHookMixin {

    @Inject(method = "retrieve(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/player/Player;)I", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z", ordinal = 0))
    private void retrieveMixin(ItemStack rod, ServerLevel serverWorld, Player playerEntity, CallbackInfoReturnable<Integer> info, @Local(ordinal = 1) ItemStack stack) {
        if (AdditionMain.FISHING_EXPERIENCE_MAP.containsKey(stack.getItem())) {
            if (AdditionMain.FISHING_EXPERIENCE_MAP.get(stack.getItem()) > 0) {
                if (AdditionMain.isLevelzLoaded) {
                    LevelExperienceOrbEntity.spawn((ServerLevel) playerEntity.level(), playerEntity.position(), AdditionMain.FISHING_EXPERIENCE_MAP.get(stack.getItem()));
                }
            }
        }
    }
}
