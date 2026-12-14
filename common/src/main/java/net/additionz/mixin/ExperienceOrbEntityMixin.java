package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.additionz.util.ChainmailUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;

@Mixin(ExperienceOrb.class)
public class ExperienceOrbEntityMixin {

    @ModifyReturnValue(method = "repairPlayerItems", at = @At("RETURN"))
    private int repairPlayerGearsMixin(int amount, ServerPlayer player, int originalAmount) {
        return amount > 0 ? ChainmailUtil.repairLinings(player, amount) : amount;
    }
}
