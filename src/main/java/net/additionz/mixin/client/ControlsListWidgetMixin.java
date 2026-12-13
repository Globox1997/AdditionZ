package net.additionz.mixin.client;

import net.additionz.access.ControlsListAccess;
import net.additionz.mixin.accessor.KeyBindingEntryAccess;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.resources.language.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Environment(EnvType.CLIENT)
@Mixin(KeyBindsList.class)
public abstract class ControlsListWidgetMixin extends ContainerObjectSelectionList<KeyBindsList.Entry> implements ControlsListAccess {

    @Unique
    private static final String CONFLICT_FILTER = "!conflict";

    @Unique
    private final List<KeyBindsList.Entry> allEntries = new ArrayList<>();

    public ControlsListWidgetMixin(Minecraft client, int width, int height, int y, int itemHeight) {
        super(client, width, height, y, itemHeight);
    }

    @Override
    public void filterKeyBindings(String search) {
        if (this.allEntries.isEmpty()) {
            this.allEntries.addAll(this.children());
        }
        String query = search.trim().toLowerCase(Locale.ROOT);
        List<KeyBindsList.Entry> filteredEntries = new ArrayList<>();
        KeyBindsList.Entry categoryEntry = null;

        for (KeyBindsList.Entry entry : this.allEntries) {
            if (entry instanceof KeyBindsList.CategoryEntry) {
                categoryEntry = entry;
            } else if (entry instanceof KeyBindsList.KeyEntry && matchesSearch(((KeyBindingEntryAccess) entry).getBinding(), query)) {
                if (categoryEntry != null) {
                    filteredEntries.add(categoryEntry);
                    categoryEntry = null;
                }
                filteredEntries.add(entry);
            }
        }
        this.replaceEntries(filteredEntries);
        this.setScrollAmount(0.0D);
        ((KeyBindsList) (Object) this).resetMappingAndUpdateButtons();
    }

    @Unique
    private static boolean hasConflict(KeyMapping keyBinding) {
        if (keyBinding.isUnbound()) {
            return false;
        }
        for (KeyMapping otherKeyBinding : Minecraft.getInstance().options.keyMappings) {
            if (otherKeyBinding != keyBinding && keyBinding.same(otherKeyBinding)) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private static boolean matchesSearch(KeyMapping keyBinding, String query) {
        if (query.isEmpty()) {
            return true;
        }
        if (query.equals(CONFLICT_FILTER)) {
            return hasConflict(keyBinding);
        }
        return I18n.get(keyBinding.getName()).toLowerCase(Locale.ROOT).contains(query) || keyBinding.getCategory().label().getString().toLowerCase(Locale.ROOT).contains(query)
                || keyBinding.getTranslatedKeyMessage().getString().toLowerCase(Locale.ROOT).contains(query);
    }
}
