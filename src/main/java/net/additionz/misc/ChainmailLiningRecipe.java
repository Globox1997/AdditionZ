package net.additionz.misc;

import java.util.ArrayList;
import java.util.List;

import net.additionz.AdditionMain;
import net.additionz.util.ChainmailUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

public class ChainmailLiningRecipe extends SpecialCraftingRecipe {

    public ChainmailLiningRecipe(CraftingRecipeCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingRecipeInput input, World world) {
        return !this.getResult(input).isEmpty();
    }

    @Override
    public ItemStack craft(CraftingRecipeInput input, RegistryWrapper.WrapperLookup lookup) {
        return this.getResult(input);
    }

    @Override
    public DefaultedList<ItemStack> getRemainder(CraftingRecipeInput input) {
        DefaultedList<ItemStack> remainder = super.getRemainder(input);
        if (input.getStackCount() == 1) {
            for (int i = 0; i < input.getSize(); i++) {
                ItemStack lining = input.getStackInSlot(i).get(AdditionMain.CHAINMAIL_LINING);
                if (lining != null) {
                    remainder.set(i, lining.copy());
                }
            }
        }
        return remainder;
    }

    private ItemStack getResult(CraftingRecipeInput input) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < input.getSize(); i++) {
            if (!input.getStackInSlot(i).isEmpty()) {
                stacks.add(input.getStackInSlot(i));
            }
        }
        if (stacks.size() == 1 && stacks.get(0).contains(AdditionMain.CHAINMAIL_LINING)) {
            ItemStack armor = stacks.get(0).copyWithCount(1);
            armor.remove(AdditionMain.CHAINMAIL_LINING);
            return armor;
        }
        if (stacks.size() == 2) {
            for (int i = 0; i < 2; i++) {
                ItemStack armor = stacks.get(i);
                ItemStack chainmail = stacks.get(1 - i);
                if (ChainmailUtil.canLine(armor, chainmail)) {
                    return ChainmailUtil.createLinedArmor(armor, chainmail);
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean fits(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AdditionMain.CHAINMAIL_LINING_SERIALIZER;
    }
}
