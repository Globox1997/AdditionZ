package net.additionz.misc;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Optional;

import net.additionz.AdditionMain;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class FletchingRecipe implements Recipe<FletchingRecipeInput> {

    public static final MapCodec<FletchingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Ingredient.CODEC.fieldOf("bottom").forGetter(recipe -> recipe.bottom), Ingredient.CODEC.fieldOf("middle").forGetter(recipe -> recipe.middle),
                    Ingredient.CODEC.fieldOf("top").forGetter(recipe -> recipe.top), ItemStackTemplate.CODEC.optionalFieldOf("addition").forGetter(recipe -> recipe.addition),
                    ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result))
            .apply(instance, FletchingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FletchingRecipe> STREAM_CODEC = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.bottom,
            Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.middle, Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.top, ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC),
            recipe -> recipe.addition, ItemStackTemplate.STREAM_CODEC, recipe -> recipe.result, FletchingRecipe::new);

    private final Ingredient bottom;
    private final Ingredient middle;
    private final Ingredient top;
    private final Optional<ItemStackTemplate> addition;
    private final ItemStackTemplate result;

    public FletchingRecipe(Ingredient bottom, Ingredient middle, Ingredient top, Optional<ItemStackTemplate> addition, ItemStackTemplate result) {
        this.bottom = bottom;
        this.middle = middle;
        this.top = top;
        this.addition = addition;
        this.result = result;
    }

    public Ingredient getBottom() {
        return this.bottom;
    }

    public Ingredient getMiddle() {
        return this.middle;
    }

    public Ingredient getTop() {
        return this.top;
    }

    public Optional<ItemStackTemplate> getAddition() {
        return this.addition;
    }

    public ItemStackTemplate getResult() {
        return this.result;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeSerializer<FletchingRecipe> getSerializer() {
        return AdditionMain.FLETCHING_SERIALIZER;
    }

    @Override
    public RecipeType<FletchingRecipe> getType() {
        return AdditionMain.FLETCHING_RECIPE;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    public List<Ingredient> getIngredients() {
        return List.of(this.bottom, this.middle, this.top);
    }

    public boolean hasAddition() {
        return this.addition.isPresent();
    }

    @Override
    public boolean matches(FletchingRecipeInput fletchingRecipeInput, Level world) {
        if (this.hasAddition()) {
            if (fletchingRecipeInput.addition() != null && !ItemStack.isSameItemSameComponents(this.addition.get().create(), fletchingRecipeInput.addition())) {
                return false;
            }
        } else if (fletchingRecipeInput.addition() != null && !fletchingRecipeInput.addition().isEmpty()) {
            return false;
        }
        return this.bottom.test(fletchingRecipeInput.bottom()) && this.middle.test(fletchingRecipeInput.middle()) && this.top.test(fletchingRecipeInput.top());
    }

    @Override
    public ItemStack assemble(FletchingRecipeInput fletchingRecipeInput) {
        ItemStack itemStack = this.result.create();
        if (this.hasAddition() && fletchingRecipeInput.addition() != null && !fletchingRecipeInput.addition().isEmpty() && !fletchingRecipeInput.addition().getComponentsPatch().isEmpty()) {
            itemStack = fletchingRecipeInput.addition().transmuteCopy(this.result.item().value(), this.result.count());
            itemStack.applyComponents(this.result.components());
        }
        return itemStack;
    }

}
