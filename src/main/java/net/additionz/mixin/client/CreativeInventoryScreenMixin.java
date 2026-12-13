package net.additionz.mixin.client;

import dev.emi.trinkets.CreativeTrinketSlot;
import dev.emi.trinkets.TrinketPlayerScreenHandler;
import dev.emi.trinkets.TrinketScreen;
import net.additionz.AdditionMain;
import net.additionz.util.TrinketUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(value = CreativeModeInventoryScreen.class, priority = 1001)
public abstract class CreativeInventoryScreenMixin extends AbstractRecipeBookScreen<CreativeModeInventoryScreen.ItemPickerMenu> implements TrinketScreen {

    @Shadow
    private static CreativeModeTab selectedTab;

    public CreativeInventoryScreenMixin(CreativeModeInventoryScreen.ItemPickerMenu screenHandler, Inventory playerInventory, Component text) {
        super(screenHandler, playerInventory, text);
    }

    @Inject(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/resources/Identifier;IIIIII)V", shift = At.Shift.AFTER, ordinal = 0))
    protected void drawBackgroundMixin(GuiGraphicsExtractor context, float delta, int mouseX, int mouseY, CallbackInfo info) {
        TrinketUtil.renderTrinketSlotsBackground(context, this.minecraft, this.leftPos, this.topPos, selectedTab.getType() == CreativeModeTab.Type.INVENTORY, 6);
    }

    @ModifyVariable(method = "slotClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen;isCreativeSlot(Lnet/minecraft/world/inventory/Slot;)Z"), ordinal = 0)
    private int onMouseClickMixin(int original, @Nullable Slot slot, int slotId, int button, ContainerInput actionType) {
        if (AdditionMain.CONFIG.trinket_slot_arrangement && slot instanceof CreativeTrinketSlot && (actionType.equals(ContainerInput.PICKUP) || actionType.equals(ContainerInput.THROW))
                && original == -999) {
            return 0;
        }
        return original;
    }

    @ModifyVariable(method = "slotClicked", at = @At("HEAD"), ordinal = 0)
    private ContainerInput onMouseClickMixin(ContainerInput original, @Nullable Slot slot, int slotId, int button, ContainerInput actionType) {
        if (AdditionMain.CONFIG.trinket_slot_arrangement && slot instanceof CreativeTrinketSlot && actionType.equals(ContainerInput.THROW) && slotId == -999) {
            return ContainerInput.PICKUP;
        }
        return original;
    }

    @Inject(method = "selectTab", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;<init>(Lnet/minecraft/world/Container;III)V"))
    private void setSelectedTabMixin(CreativeModeTab itemGroup, CallbackInfo info) {
        if (AdditionMain.CONFIG.trinket_slot_arrangement) {
            TrinketPlayerScreenHandler handler = trinkets$getHandler();

            // System.out.println(this.handler.slots);

            for (int i = handler.trinkets$getTrinketSlotStart() + (AdditionMain.isBackSlotLoaded ? -2 : 0); i < handler.trinkets$getTrinketSlotEnd() + (AdditionMain.isBackSlotLoaded ? -2 : 0); i++) {

                if (this.menu.slots.size() <= i) {
                    continue;
                }
                Slot slot = this.menu.slots.get(i);

                if (slot instanceof CreativeTrinketSlot) {
                    int slotCount = i - (handler.trinkets$getTrinketSlotStart() + (AdditionMain.isBackSlotLoaded ? -2 : 0));
                    TrinketUtil.setTrinketSlotPosition(slot, slotCount, 6);
                }
            }
        }
    }

}
