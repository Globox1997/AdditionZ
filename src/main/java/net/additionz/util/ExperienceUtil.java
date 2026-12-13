package net.additionz.util;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.additionz.AdditionMain;
import net.additionz.access.TradeOfferAccess;
import net.levelz.entity.LevelExperienceOrbEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public class ExperienceUtil {

    public static void afterTradeHelper(LivingEntity livingEntity, MerchantOffer tradeOffer, CallbackInfo info) {
        if (tradeOffer instanceof TradeOfferAccess tradeOfferAccess && tradeOfferAccess.getPlayerExperience() > 0) {
            livingEntity.level().addFreshEntity(new ExperienceOrb(livingEntity.level(), livingEntity.getX(), livingEntity.getY() + 0.5, livingEntity.getZ(), tradeOfferAccess.getPlayerExperience()));

            if (AdditionMain.isLevelzLoaded) {
                LevelExperienceOrbEntity.spawn((ServerLevel) livingEntity.level(), livingEntity.position(), tradeOfferAccess.getPlayerExperience());
            }
            info.cancel();
        }
    }

    public static void breedingHelper(LivingEntity livingEntity, CallbackInfo info) {
        if (AdditionMain.BREEDING_EXPERIENCE_MAP.containsKey(livingEntity.getType())) {
            if (AdditionMain.BREEDING_EXPERIENCE_MAP.get(livingEntity.getType()) > 0) {
                livingEntity.level().addFreshEntity(new ExperienceOrb(livingEntity.level(), livingEntity.getX(), livingEntity.getY() + 0.5, livingEntity.getZ(), AdditionMain.BREEDING_EXPERIENCE_MAP.get(livingEntity.getType())));

                if (AdditionMain.isLevelzLoaded) {
                    LevelExperienceOrbEntity.spawn((ServerLevel) livingEntity.level(), livingEntity.position(), AdditionMain.BREEDING_EXPERIENCE_MAP.get(livingEntity.getType()));
                }
            }
            info.cancel();
        }
    }

    public static boolean fishingHelper(Level world, Entity entity, ItemEntity itemEntity, Operation<Boolean> original) {
        if (AdditionMain.FISHING_EXPERIENCE_MAP.containsKey(itemEntity.getItem().getItem())) {
            if (AdditionMain.FISHING_EXPERIENCE_MAP.get(itemEntity.getItem().getItem()) > 0) {
                int experience = AdditionMain.FISHING_EXPERIENCE_MAP.get(itemEntity.getItem().getItem());

                if (AdditionMain.isLevelzLoaded) {
                    LevelExperienceOrbEntity.spawn((ServerLevel) world, entity.position(), experience);
                }
                return world.addFreshEntity(new ExperienceOrb(world, entity.getX(), entity.getY() + 0.5, entity.getZ() + 0.5, experience));
            }
            return false;
        }
        return original.call(world, entity);
    }
}
