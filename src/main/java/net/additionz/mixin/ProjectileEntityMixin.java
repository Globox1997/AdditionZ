package net.additionz.mixin;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import net.additionz.AdditionMain;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

@Mixin(Projectile.class)
public class ProjectileEntityMixin {

    @Shadow
    @Nullable
    private Entity cachedOwner;

    @ModifyArg(method = "shootFromRotation(Lnet/minecraft/world/entity/Entity;FFFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/Projectile;shoot(DDDFF)V", ordinal = 0), index = 4)
    private float setVelocityMixin(float original) {
        if (AdditionMain.CONFIG.inaccuracy_curse_enchantment && cachedOwner != null && cachedOwner instanceof LivingEntity livingEntity) {
            Optional<Holder<Enchantment>> optional = livingEntity.getUseItem().getEnchantments().keySet().stream()
                    .filter(entry -> entry.is(AdditionMain.INACCURACY_CURSE)).findFirst();
            if (optional.isPresent() && !optional.isEmpty()) {
                return (float) EnchantmentHelper.getItemEnchantmentLevel(optional.get(), livingEntity.getUseItem()) * 10f;
            }
        }
        return original;
    }
}
