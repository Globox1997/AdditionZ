package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.util.ChainmailUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;

@Mixin(Mob.class)
public class MobEntityMixin {

    @Inject(method = "populateDefaultEquipmentSlots", at = @At("TAIL"))
    private void initEquipmentMixin(RandomSource random, DifficultyInstance localDifficulty, CallbackInfo info) {
        ChainmailUtil.addMobLinings((Mob) (Object) this, random);
    }
}
