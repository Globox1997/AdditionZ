package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.util.ChainmailUtil;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.LocalDifficulty;

@Mixin(MobEntity.class)
public class MobEntityMixin {

    @Inject(method = "initEquipment", at = @At("TAIL"))
    private void initEquipmentMixin(Random random, LocalDifficulty localDifficulty, CallbackInfo info) {
        ChainmailUtil.addMobLinings((MobEntity) (Object) this, random);
    }
}
