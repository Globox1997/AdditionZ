package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.AdditionMain;
import net.additionz.util.ChainmailUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.player.Player;

@Mixin(Pufferfish.class)
public class PufferfishEntityMixin {

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void onPlayerCollisionMixin(Player player, CallbackInfo info) {
        if (AdditionMain.CONFIG.chainmail_spike_protection && ChainmailUtil.wearsChainmail(player))
            info.cancel();
    }

    @Inject(method = "touch", at = @At("HEAD"), cancellable = true)
    private void stingMixin(ServerLevel level, Mob mob, CallbackInfo info) {
        if (AdditionMain.CONFIG.chainmail_spike_protection && ChainmailUtil.wearsChainmail(mob))
            info.cancel();
    }
}
