package net.additionz.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.additionz.AdditionMain;
import net.additionz.access.IronGolemAccess;
import net.additionz.access.VillagerAccess;
import net.additionz.data.TradeOfferLoader;
import net.additionz.util.ExperienceUtil;
import net.minecraft.entity.*;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.VillagerData;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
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

@Mixin(VillagerEntity.class)
public abstract class VillagerEntityMixin extends MerchantEntity implements VillagerAccess {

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
    private static final TrackedData<Boolean> MALE = DataTracker.registerData(VillagerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    @Unique
    private final List<TradeOfferList> offerList = new ArrayList<>();
    @Unique
    private final List<String> jobList = new ArrayList<>();

    public VillagerEntityMixin(EntityType<? extends MerchantEntity> entityType, World world) {
        super(entityType, world);
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void writeCustomDataToNbtMixin(NbtCompound nbt, CallbackInfo info) {
        if (tradingPos != null) {
            nbt.putInt("TradePosX", tradingPos.getX());
            nbt.putInt("TradePosY", tradingPos.getY());
            nbt.putInt("TradePosZ", tradingPos.getZ());
        }
        nbt.putInt("TradeCount", tradeCount);
        nbt.putInt("IronGolemCount", ironGolemCount);
        nbt.putBoolean("Male", this.dataTracker.get(MALE));

        for (int i = 0; i < this.jobList.size(); ++i) {
            String jobString = "OldOffer" + i;
            nbt.putString(jobString + "OldWork", this.jobList.get(i));
            nbt.put(jobString, TradeOfferList.CODEC.encodeStart(this.getRegistryManager().getOps(NbtOps.INSTANCE), this.offerList.get(i)).getOrThrow());
        }
        nbt.putInt("JobCount", this.jobList.size());
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void readCustomDataFromNbtMixin(NbtCompound nbt, CallbackInfo info) {
        if (nbt.contains("TradePosX")) {
            tradingPos = new BlockPos(nbt.getInt("TradePosX"), nbt.getInt("TradePosY"), nbt.getInt("TradePosZ"));
        }
        tradeCount = nbt.getInt("TradeCount");
        ironGolemCount = nbt.getInt("IronGolemCount");
        this.dataTracker.set(MALE, nbt.getBoolean("Male"));

        for (int i = 0; i < nbt.getInt("JobCount"); ++i) {
            String jobString = "OldOffer" + i;
            jobList.add(nbt.getString(jobString + "OldWork"));
            if (nbt.contains(jobString, 10)) {
                TradeOfferList.CODEC.parse(this.getRegistryManager().getOps(NbtOps.INSTANCE), nbt.get(jobString)).resultOrPartial(Util.addPrefix("Failed to load offers: ", AdditionMain.LOGGER::warn))
                        .ifPresent(offers -> {
                            this.offerList.add(offers);
                        });
            }
        }
    }

    @Inject(method = "interactMob", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/VillagerEntity;beginTradeWith(Lnet/minecraft/entity/player/PlayerEntity;)V"), cancellable = true)
    private void interactMobMixin(PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult> info) {
        if (AdditionMain.CONFIG.villager_needs_space) {
            if (tradingPos == null) {
                tradingPos = this.getBlockPos();
                tradeCount++;
            } else if (tradingPos.equals(this.getBlockPos())) {
                tradeCount++;
                if (tradeCount >= 5) {
                    this.sayNo();
                    info.setReturnValue(ActionResult.success(this.getWorld().isClient()));
                }
            } else {
                tradingPos = this.getBlockPos();
                tradeCount = 1;
            }
        }
    }

    @Inject(method = "summonGolem", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/entity/passive/VillagerEntity;getBoundingBox()Lnet/minecraft/util/math/Box;"), cancellable = true)
    private void summonGolemMixin(ServerWorld world, long time, int requiredCount, CallbackInfo info) {
        if (AdditionMain.CONFIG.max_iron_golem_villager_spawn != 0 && ironGolemCount >= AdditionMain.CONFIG.max_iron_golem_villager_spawn) {
            info.cancel();
        } else {
            ironGolemCount++;
        }
    }

    @ModifyExpressionValue(method = "summonGolem", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LargeEntitySpawnHelper;trySpawnAt(Lnet/minecraft/entity/EntityType;Lnet/minecraft/entity/SpawnReason;Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/BlockPos;IIILnet/minecraft/entity/LargeEntitySpawnHelper$Requirements;)Ljava/util/Optional;"))
    private Optional<IronGolemEntity> summonGolemMarkMixin(Optional<IronGolemEntity> golem) {
        golem.ifPresent(ironGolemEntity -> ((IronGolemAccess) ironGolemEntity).setSummonedByVillager(true));
        return golem;
    }

    @Inject(method = "initDataTracker", at = @At("TAIL"))
    protected void initDataTrackerMixin(DataTracker.Builder builder, CallbackInfo info) {
        builder.add(MALE, true);
    }

    @Inject(method = "initialize", at = @At("RETURN"))
    private void initializeMixin(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, @Nullable EntityData entityData, CallbackInfoReturnable<EntityData> info) {
        this.dataTracker.set(MALE, world.getRandom().nextFloat() <= 0.5F);
    }

    @Inject(method = "fillRecipes", at = @At("HEAD"))
    private void fillRecipesStartMixin(CallbackInfo info) {
        this.previousOfferCount = ((VillagerEntity) (Object) this).getOffers().size();
    }

    @Inject(method = "fillRecipes", at = @At("TAIL"))
    private void fillRecipesMixin(CallbackInfo info) {
        VillagerEntity villagerEntity = (VillagerEntity) (Object) this;

        VillagerProfession profession = villagerEntity.getVillagerData().getProfession();
        int level = villagerEntity.getVillagerData().getLevel();

        List<TradeOffer> extraOffers = TradeOfferLoader.getTradesForProfession(profession, level, villagerEntity.getRegistryManager(), villagerEntity.getRandom());

        TradeOfferList offers = villagerEntity.getOffers();
        if (AdditionMain.CONFIG.remove_vanilla_villager_trades && this.previousOfferCount < offers.size()) {
            offers.subList(this.previousOfferCount, offers.size()).clear();
        }
        if (extraOffers.isEmpty()) {
            return;
        }
        offers.addAll(extraOffers);
    }

    @Inject(method = "afterUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/village/TradeOffer;shouldRewardPlayerExperience()Z"), cancellable = true)
    private void afterUsingMixin(TradeOffer offer, CallbackInfo info) {
        ExperienceUtil.afterTradeHelper(this, offer, info);
    }

    @Redirect(method = "prepareOffersFor", at = @At(value = "INVOKE", target = "Lnet/minecraft/village/TradeOffer;increaseSpecialPrice(I)V", ordinal = 0))
    private void prepareOffersForRedirect(TradeOffer tradeOffer, int amount) {
        if (tradeOffer.getOriginalFirstBuyItem().getCount() * AdditionMain.CONFIG.maxReputationDiscount < MathHelper.abs(amount)) {
            tradeOffer.increaseSpecialPrice(-MathHelper.floor((float) AdditionMain.CONFIG.maxReputationDiscount * tradeOffer.getOriginalFirstBuyItem().getCount()));
        } else {
            tradeOffer.increaseSpecialPrice(amount);
        }
    }

    @Redirect(method = "prepareOffersFor", at = @At(value = "INVOKE", target = "Lnet/minecraft/village/TradeOffer;increaseSpecialPrice(I)V", ordinal = 1))
    private void prepareOffersForRedirect(TradeOffer tradeOffer, int amount, PlayerEntity playerEntity) {
        double d = AdditionMain.CONFIG.baseVillagerOfTheHeroDiscount
                + AdditionMain.CONFIG.extraVillagerOfTheHeroDiscount * playerEntity.getStatusEffect(StatusEffects.HERO_OF_THE_VILLAGE).getAmplifier();
        int k = (int) Math.floor(d * (double) tradeOffer.getOriginalFirstBuyItem().getCount());
        tradeOffer.increaseSpecialPrice(-Math.max(k, 0));
    }

    @Inject(method = "setVillagerData", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/entity/passive/VillagerEntity;getVillagerData()Lnet/minecraft/village/VillagerData;"), locals = LocalCapture.CAPTURE_FAILSOFT)
    private void setVillagerDataMixin(VillagerData villagerData, CallbackInfo info, VillagerData villagerData2) {
        if (!offerList.contains(this.getOffers())) {
            offerList.add(this.getOffers());
            jobList.add(villagerData2.getProfession().toString());
        }
    }

    @ModifyVariable(method = "prepareOffersFor", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/entity/passive/VillagerEntity;getReputation(Lnet/minecraft/entity/player/PlayerEntity;)I"), ordinal = 0)
    private int prepareOffersForReputationMixin(int i) {
        if (i > AdditionMain.CONFIG.maxReputation) {
            i = AdditionMain.CONFIG.maxReputation;
        }
        return i;
    }

    @Override
    public TradeOfferList getOffers() {
        if (this.offers == null) {
            if (this.jobList != null && this.jobList.contains(((VillagerEntity) (Object) this).getVillagerData().getProfession().toString())) {
                this.offers = this.offerList.get(this.jobList.indexOf(((VillagerEntity) (Object) this).getVillagerData().getProfession().toString()));
            } else {
                this.offers = new TradeOfferList();
                this.fillRecipes();
            }
        }
        return this.offers;
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (MALE.equals(data)) {
            this.calculateDimensions();
        }
    }

    @Override
    protected EntityDimensions getBaseDimensions(EntityPose pose) {
        return !AdditionMain.CONFIG.villager_gender || isMaleVillager() ? super.getBaseDimensions(pose) : super.getBaseDimensions(pose).scaled(0.9f).withEyeHeight(1.55f);
    }

    @Shadow
    private void sayNo() {
    }

    @Override
    public float getSoundPitch() {
        if (!AdditionMain.CONFIG.villager_gender) {
            return super.getSoundPitch();
        }
        float multiplier = isMaleVillager() ? 1.0f : 1.3f;
        if (this.isBaby()) {
            return ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f + 1.5f) * multiplier;
        }
        return ((this.random.nextFloat() - this.random.nextFloat()) * 0.2f + 1.0f) * multiplier;
    }

    @Override
    public boolean isMaleVillager() {
        return this.dataTracker.get(MALE);
    }
}
