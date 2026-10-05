package net.additionz.mixin;

import net.additionz.AdditionMain;
import net.minecraft.entity.passive.WanderingTraderEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(WanderingTraderEntity.class)
public class WanderingTraderEntityMixin {

    @ModifyConstant(method = "fillRecipes", constant = @Constant(intValue = 5))
    private int fillRecipesMixin(int constant) {
        if (AdditionMain.CONFIG.wandering_trader_trade_count >= 0) {
            return AdditionMain.CONFIG.wandering_trader_trade_count;
        }
        return constant;
    }
}
