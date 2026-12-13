package net.additionz.misc;

import java.util.ArrayList;
import java.util.List;

import net.additionz.AdditionMain;
import net.additionz.util.ChainmailUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class ChainmailLiningRecipe extends CustomRecipe {

    public ChainmailLiningRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level world) {
        return !this.getResult(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider lookup) {
        return this.getResult(input);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remainder = super.getRemainingItems(input);
        if (input.ingredientCount() == 1) {
            for (int i = 0; i < input.size(); i++) {
                ItemStack lining = input.getItem(i).get(AdditionMain.CHAINMAIL_LINING);
                if (lining != null) {
                    remainder.set(i, lining.copy());
                }
            }
        }
        return remainder;
    }

    private ItemStack getResult(CraftingInput input) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) {
            if (!input.getItem(i).isEmpty()) {
                stacks.add(input.getItem(i));
            }
        }
        if (stacks.size() == 1 && stacks.get(0).has(AdditionMain.CHAINMAIL_LINING)) {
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
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AdditionMain.CHAINMAIL_LINING_SERIALIZER;
    }
}
