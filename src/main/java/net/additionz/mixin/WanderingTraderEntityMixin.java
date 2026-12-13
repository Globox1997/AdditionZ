package net.additionz.mixin;

import net.additionz.data.TradeOfferLoader;
import net.additionz.util.ExperienceUtil;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WanderingTrader.class)
public class WanderingTraderEntityMixin {

    @Inject(method = "updateTrades", at = @At("TAIL"))
    private void fillRecipesDataMixin(CallbackInfo info) {
        WanderingTrader wanderingTraderEntity = (WanderingTrader) (Object) this;
        wanderingTraderEntity.getOffers().addAll(TradeOfferLoader.getWanderingTraderTrades(wanderingTraderEntity.registryAccess(), wanderingTraderEntity.getRandom()));
    }

    @Inject(method = "rewardTradeXp", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/trading/MerchantOffer;shouldRewardExp()Z"), cancellable = true)
    private void afterUsingMixin(MerchantOffer offer, CallbackInfo info) {
        ExperienceUtil.afterTradeHelper((WanderingTrader) (Object) this, offer, info);
    }
}
