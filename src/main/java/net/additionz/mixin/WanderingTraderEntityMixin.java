package net.additionz.mixin;

import net.additionz.AdditionMain;
import net.additionz.data.TradeOfferLoader;
import net.additionz.util.ExperienceUtil;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.village.TradeOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WanderingTraderEntity.class)
public class WanderingTraderEntityMixin {

    @ModifyConstant(method = "fillRecipes", constant = @Constant(intValue = 5))
    private int fillRecipesMixin(int constant) {
        if (AdditionMain.CONFIG.wandering_trader_trade_count >= 0) {
            return AdditionMain.CONFIG.wandering_trader_trade_count;
        }
        return constant;
    }

    @Inject(method = "fillRecipes", at = @At("TAIL"))
    private void fillRecipesDataMixin(CallbackInfo info) {
        WanderingTraderEntity wanderingTraderEntity = (WanderingTraderEntity) (Object) this;
        wanderingTraderEntity.getOffers().addAll(TradeOfferLoader.getWanderingTraderTrades(wanderingTraderEntity.getRegistryManager(), wanderingTraderEntity.getRandom()));
    }

    @Inject(method = "afterUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/village/TradeOffer;shouldRewardPlayerExperience()Z"), cancellable = true)
    private void afterUsingMixin(TradeOffer offer, CallbackInfo info) {
        ExperienceUtil.afterTradeHelper((WanderingTraderEntity) (Object) this, offer, info);
    }
}
