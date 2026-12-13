package net.additionz.misc;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;
import java.util.stream.Stream;

import net.additionz.AdditionMain;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public class FletchingRecipe implements Recipe<FletchingRecipeInput> {

    private final Ingredient bottom;
    private final Ingredient middle;
    private final Ingredient top;
    private final Optional<ItemStack> addition;
    private final ItemStack result;

    public FletchingRecipe(Ingredient bottom, Ingredient middle, Ingredient top, Optional<ItemStack> addition, ItemStack result) {
        this.bottom = bottom;
        this.middle = middle;
        this.top = top;
        this.addition = addition.isPresent() ? addition : Optional.of(ItemStack.EMPTY);
        this.result = result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.createWithCapacity(4);
        ingredients.add(bottom);
        ingredients.add(middle);
        ingredients.add(top);
        ingredients.add(Ingredient.of(addition.get()));
        return ingredients;
    }

    @Override
    public ItemStack getResultItem(Provider wrapperLookup) {
        return this.result;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(Blocks.FLETCHING_TABLE);
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AdditionMain.FLETCHING_SERIALIZER;
    }

    @Override
    public RecipeType<?> getType() {
        return AdditionMain.FLETCHING_RECIPE;
    }

    // Used by ClientRecipeBook
    @Override
    public boolean isIncomplete() {
        if (!this.addition.isEmpty() && !this.addition.get().isEmpty()) {
            return false;
        }
        return Stream.of(this.bottom, this.middle, this.top).anyMatch(ingredient -> ingredient.getItems().length == 0);
    }

    public boolean hasAddition() {
        return !this.addition.isEmpty() && !this.addition.get().isEmpty();
    }

    public static class Serializer implements RecipeSerializer<FletchingRecipe> {

        public static final MapCodec<FletchingRecipe> CODEC = RecordCodecBuilder
                .mapCodec(instance -> instance.group((Ingredient.CODEC_NONEMPTY.fieldOf("bottom")).forGetter(recipe -> recipe.bottom),
                        (Ingredient.CODEC_NONEMPTY.fieldOf("middle")).forGetter(recipe -> recipe.middle), (Ingredient.CODEC_NONEMPTY.fieldOf("top")).forGetter(recipe -> recipe.top),
                        (ItemStack.OPTIONAL_CODEC.optionalFieldOf("addition")).forGetter(recipe -> recipe.addition), (ItemStack.STRICT_CODEC.fieldOf("result")).forGetter(recipe -> recipe.result))
                        .apply(instance, FletchingRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, FletchingRecipe> PACKET_CODEC = StreamCodec.of(Serializer::write, Serializer::read);

        @Override
        public MapCodec<FletchingRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FletchingRecipe> streamCodec() {
            return PACKET_CODEC;
        }

        private static FletchingRecipe read(RegistryFriendlyByteBuf buf) {
            Ingredient bottomIngredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            Ingredient middleIngredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            Ingredient topIngredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            Optional<ItemStack> additionItemStack = Optional.of(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
            ItemStack itemStack = ItemStack.STREAM_CODEC.decode(buf);
            return new FletchingRecipe(bottomIngredient, middleIngredient, topIngredient, additionItemStack, itemStack);
        }

        private static void write(RegistryFriendlyByteBuf buf, FletchingRecipe fletchingRecipe) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, fletchingRecipe.bottom);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, fletchingRecipe.middle);
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, fletchingRecipe.top);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, fletchingRecipe.addition.get());
            ItemStack.STREAM_CODEC.encode(buf, fletchingRecipe.result);
        }

    }

    @Override
    public boolean matches(FletchingRecipeInput fletchingRecipeInput, Level world) {
        if (this.hasAddition()) {
            if (fletchingRecipeInput.addition() != null && !ItemStack.isSameItemSameComponents(this.addition.get(), fletchingRecipeInput.addition())) {
                return false;
            }
        } else if (fletchingRecipeInput.addition() != null && !fletchingRecipeInput.addition().isEmpty()) {
            return false;
        }
        return this.bottom.test(fletchingRecipeInput.bottom()) && this.middle.test(fletchingRecipeInput.middle()) && this.top.test(fletchingRecipeInput.top());
    }

    @Override
    public ItemStack assemble(FletchingRecipeInput fletchingRecipeInput, Provider wrapperLookup) {
        ItemStack itemStack = this.result.copy();
        if (this.hasAddition() && fletchingRecipeInput.addition() != null && !fletchingRecipeInput.addition().isEmpty() && !fletchingRecipeInput.addition().getComponentsPatch().isEmpty()) {
            itemStack = fletchingRecipeInput.addition().transmuteCopy(this.result.getItem(), this.result.getCount());
            itemStack.applyComponents(this.result.getComponentsPatch());
        }
        return itemStack;
    }

}
