package net.additionz.neoforge.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.additionz.AdditionMain;
import net.neoforged.neoforge.common.conditions.ICondition;

public record ConfigCondition(String option) implements ICondition {

    public static final MapCodec<ConfigCondition> CODEC = Codec.STRING.fieldOf("option").xmap(ConfigCondition::new, ConfigCondition::option);

    @Override
    public boolean test(IContext context) {
        return AdditionMain.testConfigCondition(this.option);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
