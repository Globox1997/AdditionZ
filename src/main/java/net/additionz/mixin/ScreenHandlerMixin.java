package net.additionz.mixin;

import net.additionz.AdditionMain;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.emi.trinkets.TrinketSlot;
import net.additionz.util.TrinketUtil;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

@Mixin(AbstractContainerMenu.class)
public class ScreenHandlerMixin {

    @Unique
    private int trinketSlotCount = 0;
    @Unique
    private int trinketSlotIdStart = -1;

    @Shadow
    @Mutable
    @Final
    public NonNullList<Slot> slots;

    @Redirect(method = "clicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;doClick(IILnet/minecraft/world/inventory/ContainerInput;Lnet/minecraft/world/entity/player/Player;)V"))
    private void onSlotClickMixin(AbstractContainerMenu instance, int slotIndex, int button, ContainerInput actionType, Player player) {
        if (actionType.equals(ContainerInput.THROW) && AdditionMain.CONFIG.trinket_slot_arrangement && slotIndex >= trinketSlotIdStart && slotIndex <= trinketSlotIdStart + trinketSlotCount) {
            actionType = ContainerInput.PICKUP;
        }
        doClick(slotIndex, button, actionType, player);
    }

    @Inject(method = "addSlot", at = @At("RETURN"), cancellable = true)
    private void addSlotMixin(Slot slot, CallbackInfoReturnable<Slot> info) {
        if (((AbstractContainerMenu) (Object) this) instanceof InventoryMenu && slot instanceof TrinketSlot && AdditionMain.CONFIG.trinket_slot_arrangement) {
            if (trinketSlotIdStart == -1 || trinketSlotIdStart >= slots.size() - 1) {
                trinketSlotIdStart = slots.size() - 1;
                trinketSlotCount = 0;
            }

            TrinketUtil.setTrinketSlotPosition(slot, trinketSlotCount, 8);

            this.trinketSlotCount++;
            info.setReturnValue(slot);
        }

    }

    @Shadow
    private void doClick(int slotIndex, int button, ContainerInput actionType, Player player) {
    }
}
