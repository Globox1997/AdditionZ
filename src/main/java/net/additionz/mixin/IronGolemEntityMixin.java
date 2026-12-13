package net.additionz.mixin;

import java.util.UUID;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.additionz.access.AttackTimeAccess;
import net.additionz.access.IronGolemAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

@Mixin(IronGolem.class)
public abstract class IronGolemEntityMixin extends AbstractGolem implements IronGolemAccess {

    @Unique
    private static final ResourceKey<LootTable> VILLAGER_IRON_GOLEM_LOOT_TABLE = ResourceKey.create(Registries.LOOT_TABLE, AdditionMain.identifierOf("entities/villager_iron_golem"));

    @Unique
    private int repairedAngryTick = 0;
    @Unique
    private boolean summonedByVillager = false;

    public IronGolemEntityMixin(EntityType<? extends AbstractGolem> entityType, Level world) {
        super(entityType, world);
    }

    @Shadow
    private int remainingPersistentAngerTime;
    @Shadow
    @Nullable
    private UUID persistentAngerTarget;

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writeCustomDataToNbtMixin(CompoundTag nbt, CallbackInfo info) {
        nbt.putBoolean("SummonedByVillager", this.summonedByVillager);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readCustomDataFromNbtMixin(CompoundTag nbt, CallbackInfo info) {
        this.summonedByVillager = nbt.getBoolean("SummonedByVillager");
    }

    @Override
    protected ResourceKey<LootTable> getDefaultLootTable() {
        if (this.summonedByVillager && !AdditionMain.CONFIG.villager_golem_drops_iron) {
            return VILLAGER_IRON_GOLEM_LOOT_TABLE;
        }
        return super.getDefaultLootTable();
    }

    @Override
    public void setSummonedByVillager(boolean summonedByVillager) {
        this.summonedByVillager = summonedByVillager;
    }

    @Override
    public boolean isSummonedByVillager() {
        return this.summonedByVillager;
    }

    @Redirect(method = "registerGoals", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/goal/GoalSelector;addGoal(ILnet/minecraft/world/entity/ai/goal/Goal;)V", ordinal = 0))
    private void initGoalsMixin(GoalSelector goalSelector, int priority, Goal goal) {
        goalSelector.addGoal(priority, new IronGolemMeleeAttackGoal(this, 1.0, true));
    }

    @Redirect(method = "registerGoals", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/goal/GoalSelector;addGoal(ILnet/minecraft/world/entity/ai/goal/Goal;)V", ordinal = 8))
    private void initGoalsRevengeMixin(GoalSelector goalSelector, int priority, Goal goal) {
        goalSelector.addGoal(2, new IronGolemRevengeGoal(this, new Class[0]));
    }

    @Redirect(method = "registerGoals", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/goal/GoalSelector;addGoal(ILnet/minecraft/world/entity/ai/goal/Goal;)V", ordinal = 9))
    private void initGoalsActiveTargetMixin(GoalSelector goalSelector, int priority, Goal goal) {
        goalSelector.addGoal(3, new IronGolemActiveTargetGoal<Player>((IronGolem) (Object) this, Player.class, 10, true, false, ((NeutralMob) ((Object) this))::isAngryAt));
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void tickMovementMixin(CallbackInfo info) {
        if (!((IronGolem) (Object) this).level().isClientSide() && this.repairedAngryTick > 0) {
            this.repairedAngryTick--;
        }
    }

    @Inject(method = "mobInteract", at = @At(value = "RETURN", ordinal = 2))
    protected void interactMobMixin(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
        if (AdditionMain.CONFIG.iron_golem_repair_friendly && getPersistentAngerTarget() != null && player.getUUID().equals(getPersistentAngerTarget())) {
            this.repairedAngryTick = 20;
            ((AttackTimeAccess) (LivingEntity) (Object) this).setLastAttackedTime(0);
            this.setRemainingPersistentAngerTime(0);
            this.setPersistentAngerTarget(null);
            this.setTarget(null);
            this.setLastHurtByMob(null);
            this.setAggressive(false);
            this.setLastHurtByPlayer(null);
        }
    }

    @Shadow
    @Nullable
    public UUID getPersistentAngerTarget() {
        return null;
    }

    @Shadow
    public void setRemainingPersistentAngerTime(int angerTime) {
    }

    @Shadow
    public void setPersistentAngerTarget(@Nullable UUID angryAt) {
    }

    private class IronGolemMeleeAttackGoal extends MeleeAttackGoal {

        public IronGolemMeleeAttackGoal(PathfinderMob mob, double speed, boolean pauseWhenMobIdle) {
            super(mob, speed, pauseWhenMobIdle);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (!AdditionMain.CONFIG.iron_golem_repair_friendly) {
                super.checkAndPerformAttack(target);
            }
            if (target.getY() - mob.getY() > 2.5D && target.getY() - mob.getY() < 4.5D && mob.closerThan(target, 1.5D, 4.5D) && this.getTicksUntilNextAttack() <= 0) {
                this.resetAttackCooldown();
                this.mob.swing(InteractionHand.MAIN_HAND);
                this.mob.doHurtTarget(target);
            } else {
                super.checkAndPerformAttack(target);
            }
        }

    }

    private class IronGolemRevengeGoal extends HurtByTargetGoal {

        public IronGolemRevengeGoal(PathfinderMob mob, Class<?>[] noRevengeTypes) {
            super(mob, noRevengeTypes);
        }

        @Override
        public boolean canContinueToUse() {
            if (((IronGolemEntityMixin) mob).repairedAngryTick > 0) {
                return false;
            }
            return super.canContinueToUse();
        }

    }

    private class IronGolemActiveTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {
        public IronGolemActiveTargetGoal(Mob mob, Class<T> targetClass, int reciprocalChance, boolean checkVisibility, boolean checkCanNavigate, Predicate<LivingEntity> targetPredicate) {
            super(mob, targetClass, reciprocalChance, checkVisibility, checkCanNavigate, targetPredicate);
        }

        @Override
        public void start() {
            if (((IronGolemEntityMixin) mob).repairedAngryTick > 0) {
                this.target = null;
                this.stop();
            } else {
                super.start();
            }
        }

    }

}
