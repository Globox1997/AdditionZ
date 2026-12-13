package net.additionz.mixin.client;

import java.util.Iterator;
import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Util;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

@Environment(EnvType.CLIENT)
@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "getTooltipLines", at = @At(value = "TAIL"))
    private void getTooltipMixin(Item.TooltipContext context, @Nullable Player player, TooltipFlag type, CallbackInfoReturnable<List<Component>> info) {
        List<Component> list = info.getReturnValue();
        if (AdditionMain.CONFIG.show_component_tooltip) {
            ItemStack stack = (ItemStack) (Object) this;
            if (stack != null && !stack.getComponentsPatch().isEmpty()) {
                list.add(Component.translatable("text.additionz.component"));

                for (DataComponentType<?> componentType : stack.getComponentsPatch().split().added().keySet()) {
                    list.add(Component.nullToEmpty(Util.getRegisteredName(BuiltInRegistries.DATA_COMPONENT_TYPE, componentType)));
                }
            }
        }
    }
}
