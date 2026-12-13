package net.additionz.mixin.client;

import net.additionz.access.ControlsListAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(KeyBindsScreen.class)
public abstract class KeybindsScreenMixin extends OptionsSubScreen {

    @Unique
    private static final Component SEARCH_TEXT = Component.translatable("text.additionz.keybind_search");
    @Unique
    private static final Component SEARCH_HINT_TEXT = Component.translatable("text.additionz.keybind_search.hint").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY);

    @Unique
    private EditBox searchBox;

    @Shadow
    private KeyBindsList keyBindsList;

    public KeybindsScreenMixin(Screen parent, Options gameOptions, Component title) {
        super(parent, gameOptions, title);
    }

    @Override
    protected void addTitle() {
        LinearLayout header = this.layout.addToHeader(LinearLayout.vertical().spacing(4));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(this.title, this.font));
        this.searchBox = header.addChild(new EditBox(this.font, 0, 0, 200, 20, this.searchBox, SEARCH_TEXT));
        this.searchBox.setHint(SEARCH_HINT_TEXT);
        this.searchBox.setResponder(search -> this.filterKeyBindings());
        this.layout.setHeaderHeight(48);
    }

    @Inject(method = "addContents", at = @At("TAIL"))
    private void initBodyMixin(CallbackInfo info) {
        if (!this.searchBox.getValue().isEmpty()) {
            this.filterKeyBindings();
        }
    }

    @Override
    protected void setInitialFocus() {
        this.setInitialFocus(this.searchBox);
    }

    @Unique
    private void filterKeyBindings() {
        if (this.keyBindsList != null) {
            ((ControlsListAccess) this.keyBindsList).filterKeyBindings(this.searchBox.getValue());
        }
    }
}
