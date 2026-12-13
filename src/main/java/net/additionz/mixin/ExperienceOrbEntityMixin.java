package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.additionz.util.ChainmailUtil;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.server.network.ServerPlayerEntity;

@Mixin(ExperienceOrbEntity.class)
public class ExperienceOrbEntityMixin {

    @ModifyReturnValue(method = "repairPlayerGears", at = @At("RETURN"))
    private int repairPlayerGearsMixin(int amount, ServerPlayerEntity player, int originalAmount) {
        return amount > 0 ? ChainmailUtil.repairLinings(player, amount) : amount;
    }
}
