package net.additionz.compat;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.api.common.entry.type.VanillaEntryTypes;
import me.shedaniel.rei.plugin.common.displays.crafting.DefaultCustomShapelessDisplay;
import net.additionz.AdditionMain;
import net.additionz.util.ChainmailUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import java.util.List;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class AdditionzReiPlugin implements REIClientPlugin {

    public static final CategoryIdentifier<FletchingReiDisplay> FLETCHING = CategoryIdentifier.of("minecraft", "plugins/fletching");

    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new FletchingReiCategory());
        registry.addWorkstations(FLETCHING, EntryStack.of(VanillaEntryTypes.ITEM, new ItemStack(Blocks.FLETCHING_TABLE)));
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        for (List<Item> example : ChainmailUtil.LINING_EXAMPLES) {
            ItemStack armor = new ItemStack(example.get(0));
            ItemStack chainmail = new ItemStack(example.get(1));
            ItemStack linedArmor = ChainmailUtil.createLinedArmor(armor, chainmail);
            String name = BuiltInRegistries.ITEM.getKey(example.get(0)).getPath();
            registry.add(new DefaultCustomShapelessDisplay(List.of(ingredientOf(armor), ingredientOf(chainmail)), List.of(ingredientOf(linedArmor)),
                    Optional.of(AdditionMain.identifierOf("chainmail_lining/" + name))));
            registry.add(new DefaultCustomShapelessDisplay(List.of(ingredientOf(linedArmor)), List.of(ingredientOf(armor)),
                    Optional.of(AdditionMain.identifierOf("chainmail_lining/remove_" + name))));
        }
    }

    private static EntryIngredient ingredientOf(ItemStack stack) {
        return EntryIngredient.of(EntryStack.of(VanillaEntryTypes.ITEM, stack));
    }

}
