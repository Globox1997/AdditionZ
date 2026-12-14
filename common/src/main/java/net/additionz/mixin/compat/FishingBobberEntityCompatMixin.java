package net.additionz.mixin.compat;

import com.llamalad7.mixinextras.sugar.Local;
import net.additionz.AdditionMain;
import net.levelz.entity.LevelExperienceOrbEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = FishingHook.class, priority = 900)
public class FishingBobberEntityCompatMixin {

    @Inject(method = "retrieve", at = @At(value = "INVOKE_ASSIGN", shift = At.Shift.AFTER, target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
    private void useMixin(ItemStack usedItem, CallbackInfoReturnable<Integer> info, @Local Player playerEntity, @Local List<ItemStack> list) {
        for (ItemStack itemStack : list) {
            if (AdditionMain.FISHING_EXPERIENCE_MAP.containsKey(itemStack.getItem())) {
                if (AdditionMain.FISHING_EXPERIENCE_MAP.get(itemStack.getItem()) > 0) {
                    if (AdditionMain.isLevelzLoaded) {
                        LevelExperienceOrbEntity.spawn((ServerLevel) playerEntity.level(), playerEntity.position(), AdditionMain.FISHING_EXPERIENCE_MAP.get(itemStack.getItem()));
                    }
                }
            }
        }
    }
}
