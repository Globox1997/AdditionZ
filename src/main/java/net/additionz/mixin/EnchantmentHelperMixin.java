package net.additionz.mixin;

import net.additionz.AdditionMain;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.List;
import java.util.stream.Stream;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {

    @Inject(method = "getAvailableEnchantmentResults", at = @At("TAIL"), locals = LocalCapture.CAPTURE_FAILSOFT)
    private static void getPossibleEntriesMixin(int level, ItemStack stack, Stream<Holder<Enchantment>> possibleEnchantments, CallbackInfoReturnable<List<EnchantmentInstance>> info,
                                                List<EnchantmentInstance> list) {
        if (!(stack.getItem() instanceof ShieldItem)) {
            for (EnchantmentInstance entry : list) {
                if (entry.enchantment().is(AdditionMain.STAMPEDE)) {
                    list.remove(entry);
                    break;
                }
            }
        }
    }
}
