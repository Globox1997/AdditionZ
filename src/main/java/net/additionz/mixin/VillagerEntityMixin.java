package net.additionz.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.additionz.AdditionMain;
import net.additionz.access.IronGolemAccess;
import net.additionz.access.VillagerAccess;
import net.additionz.data.TradeOfferLoader;
import net.additionz.util.ExperienceUtil;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mixin(Villager.class)
public abstract class VillagerEntityMixin extends AbstractVillager implements VillagerAccess {

    @Nullable
    @Unique
    private BlockPos tradingPos = null;
    @Unique
    private int tradeCount = 0;
    @Unique
    private int ironGolemCount = 0;
    @Unique
    private int previousOfferCount = 0;
    @Unique
    private static final EntityDataAccessor<Boolean> MALE = SynchedEntityData.defineId(Villager.class, EntityDataSerializers.BOOLEAN);
    @Unique
    private final List<MerchantOffers> offerList = new ArrayList<>();
    @Unique
    private final List<String> jobList = new ArrayList<>();

    public VillagerEntityMixin(EntityType<? extends AbstractVillager> entityType, Level world) {
        super(entityType, world);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writeCustomDataToNbtMixin(CompoundTag nbt, CallbackInfo info) {
        if (tradingPos != null) {
            nbt.putInt("TradePosX", tradingPos.getX());
            nbt.putInt("TradePosY", tradingPos.getY());
            nbt.putInt("TradePosZ", tradingPos.getZ());
        }
        nbt.putInt("TradeCount", tradeCount);
        nbt.putInt("IronGolemCount", ironGolemCount);
        nbt.putBoolean("Male", this.entityData.get(MALE));

        for (int i = 0; i < this.jobList.size(); ++i) {
            String jobString = "OldOffer" + i;
            nbt.putString(jobString + "OldWork", this.jobList.get(i));
            nbt.put(jobString, MerchantOffers.CODEC.encodeStart(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), this.offerList.get(i)).getOrThrow());
        }
        nbt.putInt("JobCount", this.jobList.size());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readCustomDataFromNbtMixin(CompoundTag nbt, CallbackInfo info) {
        if (nbt.contains("TradePosX")) {
            tradingPos = new BlockPos(nbt.getInt("TradePosX"), nbt.getInt("TradePosY"), nbt.getInt("TradePosZ"));
        }
        tradeCount = nbt.getInt("TradeCount");
        ironGolemCount = nbt.getInt("IronGolemCount");
        this.entityData.set(MALE, nbt.getBoolean("Male"));

        for (int i = 0; i < nbt.getInt("JobCount"); ++i) {
            String jobString = "OldOffer" + i;
            jobList.add(nbt.getString(jobString + "OldWork"));
            if (nbt.contains(jobString, 10)) {
                MerchantOffers.CODEC.parse(this.registryAccess().createSerializationContext(NbtOps.INSTANCE), nbt.get(jobString)).resultOrPartial(Util.prefix("Failed to load offers: ", AdditionMain.LOGGER::warn))
                        .ifPresent(offers -> {
                            this.offerList.add(offers);
                        });
            }
        }
    }

    @Inject(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/npc/Villager;startTrading(Lnet/minecraft/world/entity/player/Player;)V"), cancellable = true)
    private void interactMobMixin(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
        if (AdditionMain.CONFIG.villager_needs_space) {
            if (tradingPos == null) {
                tradingPos = this.blockPosition();
                tradeCount++;
            } else if (tradingPos.equals(this.blockPosition())) {
                tradeCount++;
                if (tradeCount >= 5) {
                    this.setUnhappy();
                    info.setReturnValue(InteractionResult.sidedSuccess(this.level().isClientSide()));
                }
            } else {
                tradingPos = this.blockPosition();
                tradeCount = 1;
            }
        }
    }

    @Inject(method = "spawnGolemIfNeeded", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/entity/npc/Villager;getBoundingBox()Lnet/minecraft/world/phys/AABB;"), cancellable = true)
    private void summonGolemMixin(ServerLevel world, long time, int requiredCount, CallbackInfo info) {
        if (AdditionMain.CONFIG.max_iron_golem_villager_spawn != 0 && ironGolemCount >= AdditionMain.CONFIG.max_iron_golem_villager_spawn) {
            info.cancel();
        } else {
            ironGolemCount++;
        }
    }

    @ModifyExpressionValue(method = "spawnGolemIfNeeded", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/SpawnUtil;trySpawnMob(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/MobSpawnType;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;IIILnet/minecraft/util/SpawnUtil$Strategy;)Ljava/util/Optional;"))
    private Optional<IronGolem> summonGolemMarkMixin(Optional<IronGolem> golem) {
        golem.ifPresent(ironGolemEntity -> ((IronGolemAccess) ironGolemEntity).setSummonedByVillager(true));
        return golem;
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    protected void initDataTrackerMixin(SynchedEntityData.Builder builder, CallbackInfo info) {
        builder.define(MALE, true);
    }

    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void initializeMixin(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData, CallbackInfoReturnable<SpawnGroupData> info) {
        this.entityData.set(MALE, world.getRandom().nextFloat() <= 0.5F);
    }

    @Inject(method = "updateTrades", at = @At("HEAD"))
    private void fillRecipesStartMixin(CallbackInfo info) {
        this.previousOfferCount = ((Villager) (Object) this).getOffers().size();
    }

    @Inject(method = "updateTrades", at = @At("TAIL"))
    private void fillRecipesMixin(CallbackInfo info) {
        Villager villagerEntity = (Villager) (Object) this;

        VillagerProfession profession = villagerEntity.getVillagerData().getProfession();
        int level = villagerEntity.getVillagerData().getLevel();

        List<MerchantOffer> extraOffers = TradeOfferLoader.getTradesForProfession(profession, level, villagerEntity.registryAccess(), villagerEntity.getRandom());

        MerchantOffers offers = villagerEntity.getOffers();
        if (AdditionMain.CONFIG.remove_vanilla_villager_trades && this.previousOfferCount < offers.size()) {
            offers.subList(this.previousOfferCount, offers.size()).clear();
        }
        if (extraOffers.isEmpty()) {
            return;
        }
        offers.addAll(extraOffers);
    }

    @Inject(method = "rewardTradeXp", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/trading/MerchantOffer;shouldRewardExp()Z"), cancellable = true)
    private void afterUsingMixin(MerchantOffer offer, CallbackInfo info) {
        ExperienceUtil.afterTradeHelper(this, offer, info);
    }

    @Redirect(method = "updateSpecialPrices", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/trading/MerchantOffer;addToSpecialPriceDiff(I)V", ordinal = 0))
    private void prepareOffersForRedirect(MerchantOffer tradeOffer, int amount) {
        if (tradeOffer.getBaseCostA().getCount() * AdditionMain.CONFIG.maxReputationDiscount < Mth.abs(amount)) {
            tradeOffer.addToSpecialPriceDiff(-Mth.floor((float) AdditionMain.CONFIG.maxReputationDiscount * tradeOffer.getBaseCostA().getCount()));
        } else {
            tradeOffer.addToSpecialPriceDiff(amount);
        }
    }

    @Redirect(method = "updateSpecialPrices", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/trading/MerchantOffer;addToSpecialPriceDiff(I)V", ordinal = 1))
    private void prepareOffersForRedirect(MerchantOffer tradeOffer, int amount, Player playerEntity) {
        double d = AdditionMain.CONFIG.baseVillagerOfTheHeroDiscount
                + AdditionMain.CONFIG.extraVillagerOfTheHeroDiscount * playerEntity.getEffect(MobEffects.HERO_OF_THE_VILLAGE).getAmplifier();
        int k = (int) Math.floor(d * (double) tradeOffer.getBaseCostA().getCount());
        tradeOffer.addToSpecialPriceDiff(-Math.max(k, 0));
    }

    @Inject(method = "setVillagerData", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/entity/npc/Villager;getVillagerData()Lnet/minecraft/world/entity/npc/VillagerData;"), locals = LocalCapture.CAPTURE_FAILSOFT)
    private void setVillagerDataMixin(VillagerData villagerData, CallbackInfo info, VillagerData villagerData2) {
        if (!offerList.contains(this.getOffers())) {
            offerList.add(this.getOffers());
            jobList.add(villagerData2.getProfession().toString());
        }
    }

    @ModifyVariable(method = "updateSpecialPrices", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/entity/npc/Villager;getPlayerReputation(Lnet/minecraft/world/entity/player/Player;)I"), ordinal = 0)
    private int prepareOffersForReputationMixin(int i) {
        if (i > AdditionMain.CONFIG.maxReputation) {
            i = AdditionMain.CONFIG.maxReputation;
        }
        return i;
    }

    @Override
    public MerchantOffers getOffers() {
        if (this.offers == null) {
            if (this.jobList != null && this.jobList.contains(((Villager) (Object) this).getVillagerData().getProfession().toString())) {
                this.offers = this.offerList.get(this.jobList.indexOf(((Villager) (Object) this).getVillagerData().getProfession().toString()));
            } else {
                this.offers = new MerchantOffers();
                this.updateTrades();
            }
        }
        return this.offers;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        super.onSyncedDataUpdated(data);
        if (MALE.equals(data)) {
            this.refreshDimensions();
        }
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return !AdditionMain.CONFIG.villager_gender || isMaleVillager() ? super.getDefaultDimensions(pose) : super.getDefaultDimensions(pose).scale(0.9f).withEyeHeight(1.55f);
    }

    @Shadow
    private void setUnhappy() {
    }

    @Override
    public float getVoicePitch() {
        if (!AdditionMain.CONFIG.villager_gender) {
            return super.getVoicePitch();
        }
        float multiplier = isMaleVillager() ? 1.0f : 1.3f;
        if (this.isBaby()) {
            return ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f + 1.5f) * multiplier;
        }
        return ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f + 1.0f) * multiplier;
    }

    @Override
    public boolean isMaleVillager() {
        return this.entityData.get(MALE);
    }
}
