package net.additionz.fabric.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.additionz.util.ChainmailUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityArmorMixin {

    @Inject(method = "doHurtEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private void damageEquipmentMixin(DamageSource source, float amount, EquipmentSlot[] slots, CallbackInfo info, @Local ItemStack itemStack) {
        ChainmailUtil.damageArmorLining((LivingEntity) (Object) this, itemStack, (int) Math.max(1.0F, amount / 4.0F));
    }

}
