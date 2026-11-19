package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.AdditionMain;
import net.additionz.util.ChainmailUtil;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PufferfishEntity;
import net.minecraft.entity.player.PlayerEntity;

@Mixin(PufferfishEntity.class)
public class PufferfishEntityMixin {

    @Inject(method = "onPlayerCollision", at = @At("HEAD"), cancellable = true)
    private void onPlayerCollisionMixin(PlayerEntity player, CallbackInfo info) {
        if (AdditionMain.CONFIG.chainmail_spike_protection && ChainmailUtil.wearsChainmail(player))
            info.cancel();
    }

    @Inject(method = "sting", at = @At("HEAD"), cancellable = true)
    private void stingMixin(MobEntity mob, CallbackInfo info) {
        if (AdditionMain.CONFIG.chainmail_spike_protection && ChainmailUtil.wearsChainmail(mob))
            info.cancel();
    }
}
