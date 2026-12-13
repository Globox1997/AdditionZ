package net.additionz.mixin.client;

import net.additionz.AdditionMain;
import net.additionz.network.packet.EmptyToChestsPacket;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractRecipeBookScreen<InventoryMenu> {

    @Unique
    private static final Identifier EMPTY_TO_CHESTS_BUTTON = AdditionMain.identifierOf("textures/gui/empty_to_chests_button.png");

    public InventoryScreenMixin(InventoryMenu screenHandler, RecipeBookComponent<?> recipeBookComponent, Inventory playerInventory, Component text) {
        super(screenHandler, recipeBookComponent, playerInventory, text);
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    protected void drawBackgroundButtonMixin(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo info) {
        if (AdditionMain.CONFIG.emptyToChestsButton) {
            if (this.isHovering(AdditionMain.CONFIG.emptyToChestsButtonX, AdditionMain.CONFIG.emptyToChestsButtonY, 9, 9, mouseX, mouseY)) {
                context.blit(RenderPipelines.GUI_TEXTURED, EMPTY_TO_CHESTS_BUTTON, this.leftPos + AdditionMain.CONFIG.emptyToChestsButtonX, this.topPos + AdditionMain.CONFIG.emptyToChestsButtonY, 9.0F, 0.0F, 9, 9, 18, 9);
            } else {
                context.blit(RenderPipelines.GUI_TEXTURED, EMPTY_TO_CHESTS_BUTTON, this.leftPos + AdditionMain.CONFIG.emptyToChestsButtonX, this.topPos + AdditionMain.CONFIG.emptyToChestsButtonY, 0.0F, 0.0F, 9, 9, 18, 9);
            }
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void renderMixin(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo info) {
        if (AdditionMain.CONFIG.emptyToChestsButton && this.isHovering(AdditionMain.CONFIG.emptyToChestsButtonX, AdditionMain.CONFIG.emptyToChestsButtonY, 9, 9, mouseX, mouseY)) {
            context.setTooltipForNextFrame(Component.translatable("screen.additionz.empty_to_chests"), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (AdditionMain.CONFIG.emptyToChestsButton && event.button() == 0) {
            if (this.minecraft != null && this.hoveredSlot == null && this.isHovering(AdditionMain.CONFIG.emptyToChestsButtonX, AdditionMain.CONFIG.emptyToChestsButtonY, 9, 9, event.x(), event.y())) {
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                ClientPlayNetworking.send(new EmptyToChestsPacket());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

}
