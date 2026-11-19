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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.List;

public class AdditionzEmiPlugin implements EmiPlugin {

    public static final EmiStack FLETCHING_TABLE = EmiStack.of(Items.FLETCHING_TABLE);
    public static final EmiRecipeCategory FLETCHING_CATEGORY = new EmiRecipeCategory(Identifier.of("additionz", "fletching"), FLETCHING_TABLE,
            new EmiTexture(FletchingScreen.TEXTURE, 13, 166, 16, 16));

    @Override
    public void register(EmiRegistry emiRegistry) {
        emiRegistry.addCategory(FLETCHING_CATEGORY);
        emiRegistry.addWorkstation(FLETCHING_CATEGORY, FLETCHING_TABLE);
        RecipeManager manager = emiRegistry.getRecipeManager();
        for (RecipeEntry<FletchingRecipe> recipe : manager.listAllOfType(AdditionMain.FLETCHING_RECIPE)) {
            emiRegistry.addRecipe(new FletchingEmiRecipe(recipe.value()));
        }
        for (List<Item> example : ChainmailUtil.LINING_EXAMPLES) {
            ItemStack armor = new ItemStack(example.get(0));
            ItemStack chainmail = new ItemStack(example.get(1));
            ItemStack linedArmor = ChainmailUtil.createLinedArmor(armor, chainmail);
            String name = Registries.ITEM.getId(example.get(0)).getPath();
            emiRegistry.addRecipe(new EmiCraftingRecipe(List.of(EmiStack.of(armor), EmiStack.of(chainmail)), EmiStack.of(linedArmor), AdditionMain.identifierOf("/chainmail_lining/" + name), true));
            emiRegistry.addRecipe(new EmiCraftingRecipe(List.of(EmiStack.of(linedArmor).setRemainder(EmiStack.of(chainmail))), EmiStack.of(armor),
                    AdditionMain.identifierOf("/chainmail_lining/remove_" + name), true));
        }
    }

}
