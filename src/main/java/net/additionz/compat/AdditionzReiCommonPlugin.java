package net.additionz.compat;

import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import net.additionz.AdditionMain;
import net.additionz.misc.FletchingRecipe;

public class AdditionzReiCommonPlugin implements REICommonPlugin {

    @Override
    public void registerDisplays(ServerDisplayRegistry registry) {
        registry.beginRecipeFiller(FletchingRecipe.class).filterType(AdditionMain.FLETCHING_RECIPE).fill(FletchingReiDisplay::new);
    }

    @Override
    public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
        registry.register(AdditionMain.identifierOf("fletching"), FletchingReiDisplay.SERIALIZER);
    }

}
