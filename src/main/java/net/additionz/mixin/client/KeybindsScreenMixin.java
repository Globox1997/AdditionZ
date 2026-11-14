package net.additionz.mixin.client;

import net.additionz.access.ControlsListAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.ControlsListWidget;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.widget.TextWidget;
import net.minecraft.client.option.GameOptions;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(KeybindsScreen.class)
public abstract class KeybindsScreenMixin extends GameOptionsScreen {

    @Unique
    private static final Text SEARCH_TEXT = Text.translatable("text.additionz.keybind_search");
    @Unique
    private static final Text SEARCH_HINT_TEXT = Text.translatable("text.additionz.keybind_search.hint").formatted(Formatting.ITALIC, Formatting.GRAY);

    @Unique
    private TextFieldWidget searchBox;

    @Shadow
    private ControlsListWidget controlsList;

    public KeybindsScreenMixin(Screen parent, GameOptions gameOptions, Text title) {
        super(parent, gameOptions, title);
    }

    @Override
    protected void initHeader() {
        DirectionalLayoutWidget header = this.layout.addHeader(DirectionalLayoutWidget.vertical().spacing(4));
        header.getMainPositioner().alignHorizontalCenter();
        header.add(new TextWidget(this.title, this.textRenderer));
        this.searchBox = header.add(new TextFieldWidget(this.textRenderer, 0, 0, 200, 20, this.searchBox, SEARCH_TEXT));
        this.searchBox.setPlaceholder(SEARCH_HINT_TEXT);
        this.searchBox.setChangedListener(search -> this.filterKeyBindings());
        this.layout.setHeaderHeight(48);
    }

    @Inject(method = "initBody", at = @At("TAIL"))
    private void initBodyMixin(CallbackInfo info) {
        if (!this.searchBox.getText().isEmpty()) {
            this.filterKeyBindings();
        }
    }

    @Override
    protected void setInitialFocus() {
        this.setInitialFocus(this.searchBox);
    }

    @Unique
    private void filterKeyBindings() {
        if (this.controlsList != null) {
            ((ControlsListAccess) this.controlsList).filterKeyBindings(this.searchBox.getText());
        }
    }
}
