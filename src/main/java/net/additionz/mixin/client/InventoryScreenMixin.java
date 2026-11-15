package net.additionz.mixin.client;

import net.additionz.AdditionMain;
import net.additionz.network.packet.EmptyToChestsPacket;
import net.additionz.util.TrinketUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractInventoryScreen<PlayerScreenHandler> {

    @Shadow
    @Mutable
    @Final
    private RecipeBookWidget recipeBook;

    @Unique
    private static final Identifier EMPTY_TO_CHESTS_BUTTON = AdditionMain.identifierOf("textures/gui/empty_to_chests_button.png");
    @Unique
    private static final boolean TRINKETS_LOADED = FabricLoader.getInstance().isModLoaded("trinkets");

    public InventoryScreenMixin(PlayerScreenHandler screenHandler, PlayerInventory playerInventory, Text text) {
        super(screenHandler, playerInventory, text);
    }

    @Inject(method = "drawBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Lnet/minecraft/util/Identifier;IIIIII)V", shift = Shift.AFTER))
    protected void drawBackgroundMixin(DrawContext context, float delta, int mouseX, int mouseY, CallbackInfo info) {
        if (TRINKETS_LOADED) {
            TrinketUtil.renderTrinketSlotsBackground(context, this.client, this.x, this.y, !this.recipeBook.isOpen(), 8);
        }
    }

    @Inject(method = "drawBackground", at = @At("TAIL"))
    protected void drawBackgroundButtonMixin(DrawContext context, float delta, int mouseX, int mouseY, CallbackInfo info) {
        if (AdditionMain.CONFIG.emptyToChestsButton) {
            if (this.isPointWithinBounds(AdditionMain.CONFIG.emptyToChestsButtonX, AdditionMain.CONFIG.emptyToChestsButtonY, 9, 9, mouseX, mouseY)) {
                context.drawTexture(EMPTY_TO_CHESTS_BUTTON, this.x + AdditionMain.CONFIG.emptyToChestsButtonX, this.y + AdditionMain.CONFIG.emptyToChestsButtonY, 9, 0, 9, 9, 18, 9);
            } else {
                context.drawTexture(EMPTY_TO_CHESTS_BUTTON, this.x + AdditionMain.CONFIG.emptyToChestsButtonX, this.y + AdditionMain.CONFIG.emptyToChestsButtonY, 0, 0, 9, 9, 18, 9);
            }
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void renderMixin(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo info) {
        if (AdditionMain.CONFIG.emptyToChestsButton && this.isPointWithinBounds(AdditionMain.CONFIG.emptyToChestsButtonX, AdditionMain.CONFIG.emptyToChestsButtonY, 9, 9, mouseX, mouseY)) {
            context.drawTooltip(this.textRenderer, Text.translatable("screen.additionz.empty_to_chests"), mouseX, mouseY);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void mouseClickedMixin(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> info) {
        if (AdditionMain.CONFIG.emptyToChestsButton && button == 0) {
            if (this.client != null && this.focusedSlot == null && this.isPointWithinBounds(AdditionMain.CONFIG.emptyToChestsButtonX, AdditionMain.CONFIG.emptyToChestsButtonY, 9, 9, mouseX, mouseY)) {
                this.client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                ClientPlayNetworking.send(new EmptyToChestsPacket());
                info.setReturnValue(true);
            }
        }
    }

}
