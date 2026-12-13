package net.additionz.mixin;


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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityReference;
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
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@Mixin(IronGolem.class)
public abstract class IronGolemEntityMixin extends AbstractGolem implements IronGolemAccess {


    @Unique
    private int repairedAngryTick = 0;
    @Unique
    private boolean summonedByVillager = false;

    public IronGolemEntityMixin(EntityType<? extends AbstractGolem> entityType, Level world) {
        super(entityType, world);
    }


    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writeCustomDataToNbtMixin(ValueOutput nbt, CallbackInfo info) {
        nbt.putBoolean("SummonedByVillager", this.summonedByVillager);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readCustomDataFromNbtMixin(ValueInput nbt, CallbackInfo info) {
        this.summonedByVillager = nbt.getBooleanOr("SummonedByVillager", false);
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
        if (AdditionMain.CONFIG.iron_golem_repair_friendly && getPersistentAngerTarget() != null && player.getUUID().equals(getPersistentAngerTarget().getUUID())) {
            this.repairedAngryTick = 20;
            ((AttackTimeAccess) (LivingEntity) (Object) this).setLastAttackedTime(0);
            this.setPersistentAngerEndTime(0L);
            this.setPersistentAngerTarget(null);
            this.setTarget(null);
            this.setLastHurtByMob(null);
            this.setAggressive(false);
            this.lastHurtByPlayer = null;
            this.lastHurtByPlayerMemoryTime = 0;
        }
    }

    @Shadow
    @Nullable
    public EntityReference<LivingEntity> getPersistentAngerTarget() {
        return null;
    }

    @Shadow
    public void setPersistentAngerEndTime(long endTime) {
    }

    @Shadow
    public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> persistentAngerTarget) {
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
                this.mob.swingForAttack(InteractionHand.MAIN_HAND);
                this.mob.doHurtTarget(getServerLevel(this.mob), target);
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
        public IronGolemActiveTargetGoal(Mob mob, Class<T> targetClass, int reciprocalChance, boolean checkVisibility, boolean checkCanNavigate, TargetingConditions.Selector targetPredicate) {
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
