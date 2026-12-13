package net.additionz.mixin.client;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.AdditionMain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public class HandledScreenMixin {

    @Unique
    private static final Identifier SLOT_HIGHLIT = AdditionMain.identifierOf("textures/gui/slot_highlight.png");

    @Shadow
    @Nullable
    protected Slot hoveredSlot;

    @Inject(method = "extractSlotHighlightBack", at = @At("HEAD"), cancellable = true)
    private void extractSlotHighlightBackMixin(GuiGraphicsExtractor context, CallbackInfo info) {
        if (AdditionMain.CONFIG.change_slot_highlight) {
            info.cancel();
        }
    }

    @Inject(method = "extractSlotHighlightFront", at = @At("HEAD"), cancellable = true)
    private void extractSlotHighlightFrontMixin(GuiGraphicsExtractor context, CallbackInfo info) {
        if (AdditionMain.CONFIG.change_slot_highlight) {
            if (this.hoveredSlot != null && this.hoveredSlot.isHighlightable()) {
                context.blit(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIT, this.hoveredSlot.x, this.hoveredSlot.y, 0.0F, 0.0F, 16, 16, 16, 16);
            }
            info.cancel();
        }
    }
}
