package net.additionz.compat;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.api.common.entry.type.VanillaEntryTypes;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.additionz.misc.FletchingRecipe;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class FletchingReiDisplay extends BasicDisplay {

    public static final DisplaySerializer<FletchingReiDisplay> SERIALIZER = DisplaySerializer.of(
            RecordCodecBuilder.mapCodec(instance -> instance.group(EntryIngredient.codec().listOf().fieldOf("inputs").forGetter(FletchingReiDisplay::getInputEntries),
                    EntryIngredient.codec().listOf().fieldOf("outputs").forGetter(FletchingReiDisplay::getOutputEntries),
                    Identifier.CODEC.optionalFieldOf("location").forGetter(FletchingReiDisplay::getDisplayLocation)).apply(instance, FletchingReiDisplay::new)),
            StreamCodec.composite(EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), FletchingReiDisplay::getInputEntries,
                    EntryIngredient.streamCodec().apply(ByteBufCodecs.list()), FletchingReiDisplay::getOutputEntries, ByteBufCodecs.optional(Identifier.STREAM_CODEC),
                    FletchingReiDisplay::getDisplayLocation, FletchingReiDisplay::new));

    public FletchingReiDisplay(RecipeHolder<FletchingRecipe> recipe) {
        this(createInputs(recipe.value()), Collections.singletonList(EntryIngredient.of(EntryStack.of(VanillaEntryTypes.ITEM, recipe.value().getResult().create()))), Optional.empty());
    }

    public FletchingReiDisplay(List<EntryIngredient> inputs, List<EntryIngredient> outputs, Optional<Identifier> location) {
        super(inputs, outputs, location);
    }

    private static List<EntryIngredient> createInputs(FletchingRecipe recipe) {
        List<EntryIngredient> inputs = new ArrayList<>(EntryIngredients.ofIngredients(recipe.getIngredients()));
        inputs.add(recipe.getAddition().map(addition -> EntryIngredient.of(EntryStack.of(VanillaEntryTypes.ITEM, addition.create()))).orElse(EntryIngredient.empty()));
        return inputs;
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return AdditionzReiPlugin.FLETCHING;
    }

    @Override
    public DisplaySerializer<? extends FletchingReiDisplay> getSerializer() {
        return SERIALIZER;
    }
}
