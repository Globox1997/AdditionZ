package net.additionz.mixin;

import java.util.Optional;

import com.llamalad7.mixinextras.sugar.Local;

import net.additionz.AdditionMain;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(ProjectileWeaponItem.class)
public class RangedWeaponItemMixin {

    @Inject(method = "createProjectile", at = @At("TAIL"), locals = LocalCapture.CAPTURE_FAILSOFT)
    private void createArrowEntityMixin(Level world, LivingEntity shooter, ItemStack weaponStack, ItemStack projectileStack, boolean critical, CallbackInfoReturnable<Projectile> info, ArrowItem arrowItem2, AbstractArrow persistentProjectileEntity) {
        if (shooter instanceof Player playerEntity) {
            double bonusDamage = playerEntity.getAttributeValue(AdditionMain.GENERIC_RANGE_ATTACK_DAMAGE) - AdditionMain.GENERIC_RANGE_ATTACK_DAMAGE.value().getDefaultValue();
            if (bonusDamage != 0.0D) {
                persistentProjectileEntity.setBaseDamage(Math.max(0.0D, persistentProjectileEntity.getBaseDamage() + bonusDamage));
            }
        }
    }

    @ModifyVariable(method = "shoot", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private float shootAllMixin(float divergence, @Local(argsOnly = true) ItemStack stack) {
        if (AdditionMain.CONFIG.inaccuracy_curse_enchantment) {
            Optional<Holder<Enchantment>> optional = stack.getEnchantments().keySet().stream().filter(entry -> entry.is(AdditionMain.INACCURACY_CURSE)).findFirst();
            if (optional.isPresent()) {
                return (float) EnchantmentHelper.getItemEnchantmentLevel(optional.get(), stack) * 10f;
            }
        }
        return divergence;
    }
}
