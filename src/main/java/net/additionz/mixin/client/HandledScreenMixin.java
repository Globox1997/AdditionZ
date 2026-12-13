package net.additionz.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.additionz.AdditionMain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(AbstractContainerScreen.class)
public class HandledScreenMixin {

    @Unique
    private static final ResourceLocation SLOT_HIGHLIT = AdditionMain.identifierOf("textures/gui/slot_highlight.png");

    @Inject(method = "renderSlotHighlight", at = @At("HEAD"), cancellable = true)
    private static void drawSlotHighlightMixin(GuiGraphics context, int x, int y, int z, CallbackInfo info) {
        if (AdditionMain.CONFIG.change_slot_highlight) {
            context.pose().pushPose();
            RenderSystem.enableBlend();
            context.blit(SLOT_HIGHLIT, x, y, 0, 0, 16, 16, 16, 16);
            RenderSystem.disableBlend();
            context.pose().popPose();
            info.cancel();
        }
    }
}
