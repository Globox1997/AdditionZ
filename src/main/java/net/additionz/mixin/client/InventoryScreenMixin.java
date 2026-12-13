package net.additionz.mixin.client;

import net.additionz.AdditionMain;
import net.additionz.network.packet.EmptyToChestsPacket;
import net.additionz.util.TrinketUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends EffectRenderingInventoryScreen<InventoryMenu> {

    @Shadow
    @Mutable
    @Final
    private RecipeBookComponent recipeBookComponent;

    @Unique
    private static final ResourceLocation EMPTY_TO_CHESTS_BUTTON = AdditionMain.identifierOf("textures/gui/empty_to_chests_button.png");
    @Unique
    private static final boolean TRINKETS_LOADED = FabricLoader.getInstance().isModLoaded("trinkets");

    public InventoryScreenMixin(InventoryMenu screenHandler, Inventory playerInventory, Component text) {
        super(screenHandler, playerInventory, text);
    }

    @Inject(method = "renderBg", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V", shift = Shift.AFTER))
    protected void drawBackgroundMixin(GuiGraphics context, float delta, int mouseX, int mouseY, CallbackInfo info) {
        if (TRINKETS_LOADED) {
            TrinketUtil.renderTrinketSlotsBackground(context, this.minecraft, this.leftPos, this.topPos, !this.recipeBookComponent.isVisible(), 8);
        }
    }

    @Inject(method = "renderBg", at = @At("TAIL"))
    protected void drawBackgroundButtonMixin(GuiGraphics context, float delta, int mouseX, int mouseY, CallbackInfo info) {
        if (AdditionMain.CONFIG.emptyToChestsButton) {
            if (this.isHovering(AdditionMain.CONFIG.emptyToChestsButtonX, AdditionMain.CONFIG.emptyToChestsButtonY, 9, 9, mouseX, mouseY)) {
                context.blit(EMPTY_TO_CHESTS_BUTTON, this.leftPos + AdditionMain.CONFIG.emptyToChestsButtonX, this.topPos + AdditionMain.CONFIG.emptyToChestsButtonY, 9, 0, 9, 9, 18, 9);
            } else {
                context.blit(EMPTY_TO_CHESTS_BUTTON, this.leftPos + AdditionMain.CONFIG.emptyToChestsButtonX, this.topPos + AdditionMain.CONFIG.emptyToChestsButtonY, 0, 0, 9, 9, 18, 9);
            }
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void renderMixin(GuiGraphics context, int mouseX, int mouseY, float delta, CallbackInfo info) {
        if (AdditionMain.CONFIG.emptyToChestsButton && this.isHovering(AdditionMain.CONFIG.emptyToChestsButtonX, AdditionMain.CONFIG.emptyToChestsButtonY, 9, 9, mouseX, mouseY)) {
            context.renderTooltip(this.font, Component.translatable("screen.additionz.empty_to_chests"), mouseX, mouseY);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void mouseClickedMixin(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> info) {
        if (AdditionMain.CONFIG.emptyToChestsButton && button == 0) {
            if (this.minecraft != null && this.hoveredSlot == null && this.isHovering(AdditionMain.CONFIG.emptyToChestsButtonX, AdditionMain.CONFIG.emptyToChestsButtonY, 9, 9, mouseX, mouseY)) {
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                ClientPlayNetworking.send(new EmptyToChestsPacket());
                info.setReturnValue(true);
            }
        }
    }

}
