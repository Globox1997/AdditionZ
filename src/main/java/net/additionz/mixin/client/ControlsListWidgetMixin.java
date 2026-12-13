package net.additionz.mixin.client;

import net.additionz.access.ControlsListAccess;
import net.additionz.mixin.accessor.KeyBindingEntryAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.option.ControlsListWidget;
import net.minecraft.client.gui.widget.ElementListWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.resource.language.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Environment(EnvType.CLIENT)
@Mixin(ControlsListWidget.class)
public abstract class ControlsListWidgetMixin extends ElementListWidget<ControlsListWidget.Entry> implements ControlsListAccess {

    @Unique
    private static final String CONFLICT_FILTER = "!conflict";

    @Unique
    private final List<ControlsListWidget.Entry> allEntries = new ArrayList<>();

    public ControlsListWidgetMixin(MinecraftClient client, int width, int height, int y, int itemHeight) {
        super(client, width, height, y, itemHeight);
    }

    @Override
    public void filterKeyBindings(String search) {
        if (this.allEntries.isEmpty()) {
            this.allEntries.addAll(this.children());
        }
        String query = search.trim().toLowerCase(Locale.ROOT);
        List<ControlsListWidget.Entry> filteredEntries = new ArrayList<>();
        ControlsListWidget.Entry categoryEntry = null;

        for (ControlsListWidget.Entry entry : this.allEntries) {
            if (entry instanceof ControlsListWidget.CategoryEntry) {
                categoryEntry = entry;
            } else if (entry instanceof ControlsListWidget.KeyBindingEntry && matchesSearch(((KeyBindingEntryAccess) entry).getBinding(), query)) {
                if (categoryEntry != null) {
                    filteredEntries.add(categoryEntry);
                    categoryEntry = null;
                }
                filteredEntries.add(entry);
            }
        }
        this.replaceEntries(filteredEntries);
        this.setScrollAmount(0.0D);
        ((ControlsListWidget) (Object) this).update();
    }

    @Unique
    private static boolean hasConflict(KeyBinding keyBinding) {
        if (keyBinding.isUnbound()) {
            return false;
        }
        for (KeyBinding otherKeyBinding : MinecraftClient.getInstance().options.allKeys) {
            if (otherKeyBinding != keyBinding && keyBinding.equals(otherKeyBinding)) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private static boolean matchesSearch(KeyBinding keyBinding, String query) {
        if (query.isEmpty()) {
            return true;
        }
        if (query.equals(CONFLICT_FILTER)) {
            return hasConflict(keyBinding);
        }
        return I18n.translate(keyBinding.getTranslationKey()).toLowerCase(Locale.ROOT).contains(query) || I18n.translate(keyBinding.getCategory()).toLowerCase(Locale.ROOT).contains(query)
                || keyBinding.getBoundKeyLocalizedText().getString().toLowerCase(Locale.ROOT).contains(query);
    }
}
