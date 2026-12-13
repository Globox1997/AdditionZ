package net.additionz.compat;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.common.displays.crafting.DefaultCustomShapelessDisplay;
import net.additionz.AdditionMain;
import net.additionz.misc.FletchingRecipe;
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
        registry.addWorkstations(FLETCHING, EntryStacks.of(Blocks.FLETCHING_TABLE));
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        registry.registerRecipeFiller(FletchingRecipe.class, AdditionMain.FLETCHING_RECIPE, FletchingReiDisplay::new);
        for (List<Item> example : ChainmailUtil.LINING_EXAMPLES) {
            ItemStack armor = new ItemStack(example.get(0));
            ItemStack chainmail = new ItemStack(example.get(1));
            ItemStack linedArmor = ChainmailUtil.createLinedArmor(armor, chainmail);
            String name = BuiltInRegistries.ITEM.getKey(example.get(0)).getPath();
            registry.add(DefaultCustomShapelessDisplay.simple(List.of(EntryIngredients.of(armor), EntryIngredients.of(chainmail)), List.of(EntryIngredients.of(linedArmor)),
                    Optional.of(AdditionMain.identifierOf("chainmail_lining/" + name))));
            registry.add(DefaultCustomShapelessDisplay.simple(List.of(EntryIngredients.of(linedArmor)), List.of(EntryIngredients.of(armor)),
                    Optional.of(AdditionMain.identifierOf("chainmail_lining/remove_" + name))));
        }
    }// registry.registerRecipeFiller(SmeltingRecipe.class, RecipeType.SMELTING, DefaultSmeltingDisplay::new);

    @Override
    public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
        registry.register(FLETCHING, FletchingReiDisplay.serializer());
    }

}
