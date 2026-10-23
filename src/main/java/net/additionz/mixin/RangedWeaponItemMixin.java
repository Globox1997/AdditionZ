package net.additionz.mixin;

import java.util.Optional;

import com.llamalad7.mixinextras.sugar.Local;

import net.additionz.AdditionMain;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(RangedWeaponItem.class)
public class RangedWeaponItemMixin {

    @Inject(method = "createArrowEntity", at = @At("TAIL"), locals = LocalCapture.CAPTURE_FAILSOFT)
    private void createArrowEntityMixin(World world, LivingEntity shooter, ItemStack weaponStack, ItemStack projectileStack, boolean critical, CallbackInfoReturnable<ProjectileEntity> info, ArrowItem arrowItem2, PersistentProjectileEntity persistentProjectileEntity) {
        if (shooter instanceof PlayerEntity playerEntity) {
            double bonusDamage = playerEntity.getAttributeValue(AdditionMain.GENERIC_RANGE_ATTACK_DAMAGE) - AdditionMain.GENERIC_RANGE_ATTACK_DAMAGE.value().getDefaultValue();
            if (bonusDamage != 0.0D) {
                persistentProjectileEntity.setDamage(Math.max(0.0D, persistentProjectileEntity.getDamage() + bonusDamage));
            }
        }
    }

    @ModifyVariable(method = "shootAll", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private float shootAllMixin(float divergence, @Local(argsOnly = true) ItemStack stack) {
        if (AdditionMain.CONFIG.inaccuracy_curse_enchantment) {
            Optional<RegistryEntry<Enchantment>> optional = stack.getEnchantments().getEnchantments().stream().filter(entry -> entry.matchesId(AdditionMain.INACCURACY_CURSE)).findFirst();
            if (optional.isPresent()) {
                return (float) EnchantmentHelper.getLevel(optional.get(), stack) * 10f;
            }
        }
        return divergence;
    }
}
