package net.additionz.mixin;

import java.util.function.BiConsumer;

import org.apache.commons.lang3.function.TriConsumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.util.ChainmailUtil;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Lorg/apache/commons/lang3/function/TriConsumer;)V", at = @At("TAIL"))
    private void applyAttributeModifierMixin(EquipmentSlotGroup slot, TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> attributeModifierConsumer, CallbackInfo info) {
        EquipmentSlot armorSlot = ChainmailUtil.getArmorSlot((ItemStack) (Object) this);
        if (armorSlot != null && slot == EquipmentSlotGroup.bySlot(armorSlot)) {
            ChainmailUtil.applyLiningModifier((ItemStack) (Object) this, armorSlot,
                    (attribute, modifier) -> attributeModifierConsumer.accept(attribute, modifier, ItemAttributeModifiers.Display.attributeModifiers()));
        }
    }

    @Inject(method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V", at = @At("TAIL"))
    private void applyAttributeModifiersMixin(EquipmentSlot slot, BiConsumer<Holder<Attribute>, AttributeModifier> attributeModifierConsumer, CallbackInfo info) {
        ChainmailUtil.applyLiningModifier((ItemStack) (Object) this, slot, attributeModifierConsumer);
    }
}
