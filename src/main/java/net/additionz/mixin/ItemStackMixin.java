package net.additionz.mixin;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.AdditionMain;
import net.additionz.util.ChainmailUtil;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"), cancellable = true)
    private void damage(int amount, ServerLevel world, @Nullable ServerPlayer player, Consumer<Item> breakCallback, CallbackInfo info) {
        if (player != null && AdditionMain.tryUseTotemOfNonBreaking(player, (ItemStack) (Object) this)) {
            info.cancel();
        }
    }

    @Inject(method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V", at = @At("TAIL"))
    private void applyAttributeModifierMixin(EquipmentSlotGroup slot, BiConsumer<Holder<Attribute>, AttributeModifier> attributeModifierConsumer, CallbackInfo info) {
        EquipmentSlot armorSlot = ChainmailUtil.getArmorSlot((ItemStack) (Object) this);
        if (armorSlot != null && slot == EquipmentSlotGroup.bySlot(armorSlot)) {
            ChainmailUtil.applyLiningModifier((ItemStack) (Object) this, armorSlot, attributeModifierConsumer);
        }
    }

    @Inject(method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V", at = @At("TAIL"))
    private void applyAttributeModifiersMixin(EquipmentSlot slot, BiConsumer<Holder<Attribute>, AttributeModifier> attributeModifierConsumer, CallbackInfo info) {
        ChainmailUtil.applyLiningModifier((ItemStack) (Object) this, slot, attributeModifierConsumer);
    }
}
