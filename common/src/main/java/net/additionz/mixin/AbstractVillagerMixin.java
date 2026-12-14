package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.additionz.AdditionMain;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.TradeSets;

@Mixin(AbstractVillager.class)
public class AbstractVillagerMixin {

    @ModifyExpressionValue(method = "addOffersFromTradeSet", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/trading/TradeSet;calculateNumberOfTrades(Lnet/minecraft/world/level/storage/loot/LootContext;)I"))
    private int addOffersFromTradeSetMixin(int original, @Local(argsOnly = true) ResourceKey<TradeSet> resourceKey) {
        if ((Object) this instanceof WanderingTrader && resourceKey == TradeSets.WANDERING_TRADER_COMMON && AdditionMain.CONFIG.wandering_trader_trade_count >= 0) {
            return AdditionMain.CONFIG.wandering_trader_trade_count;
        }
        return original;
    }
}
