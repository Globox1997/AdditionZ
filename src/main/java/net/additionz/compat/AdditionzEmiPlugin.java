package net.additionz.compat;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiStack;
import net.additionz.AdditionMain;
import net.additionz.misc.FletchingRecipe;
import net.additionz.misc.FletchingScreen;
import net.additionz.util.ChainmailUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import java.util.List;

public class AdditionzEmiPlugin implements EmiPlugin {

    public static final EmiStack FLETCHING_TABLE = EmiStack.of(Items.FLETCHING_TABLE);
    public static final EmiRecipeCategory FLETCHING_CATEGORY = new EmiRecipeCategory(ResourceLocation.fromNamespaceAndPath("additionz", "fletching"), FLETCHING_TABLE,
            new EmiTexture(FletchingScreen.TEXTURE, 13, 166, 16, 16));

    @Override
    public void register(EmiRegistry emiRegistry) {
        emiRegistry.addCategory(FLETCHING_CATEGORY);
        emiRegistry.addWorkstation(FLETCHING_CATEGORY, FLETCHING_TABLE);
        RecipeManager manager = emiRegistry.getRecipeManager();
        for (RecipeHolder<FletchingRecipe> recipe : manager.getAllRecipesFor(AdditionMain.FLETCHING_RECIPE)) {
            emiRegistry.addRecipe(new FletchingEmiRecipe(recipe.value()));
        }
        for (List<Item> example : ChainmailUtil.LINING_EXAMPLES) {
            ItemStack armor = new ItemStack(example.get(0));
            ItemStack chainmail = new ItemStack(example.get(1));
            ItemStack linedArmor = ChainmailUtil.createLinedArmor(armor, chainmail);
            String name = BuiltInRegistries.ITEM.getKey(example.get(0)).getPath();
            emiRegistry.addRecipe(new EmiCraftingRecipe(List.of(EmiStack.of(armor), EmiStack.of(chainmail)), EmiStack.of(linedArmor), AdditionMain.identifierOf("/chainmail_lining/" + name), true));
            emiRegistry.addRecipe(new EmiCraftingRecipe(List.of(EmiStack.of(linedArmor).setRemainder(EmiStack.of(chainmail))), EmiStack.of(armor),
                    AdditionMain.identifierOf("/chainmail_lining/remove_" + name), true));
        }
    }

}
