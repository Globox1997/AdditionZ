package net.additionz.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.additionz.AdditionMain;
import net.additionz.access.AttackTimeAccess;
import net.additionz.access.PassiveAgeAccess;
import net.additionz.access.StuckArrowAccess;
import net.additionz.mixin.accessor.MobEntityAccess;
import net.additionz.util.ChainmailUtil;
import net.additionz.util.ShieldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements AttackTimeAccess, StuckArrowAccess {

    @Unique
    private static final int MAX_STUCK_ARROW_STACKS = 32;
    @Unique
    private final List<ItemStack> stuckArrowStacks = new ArrayList<>();

    @Shadow
    private int lastHurtByMobTimestamp;

    @Unique
    private static final ResourceLocation PATH_BOOST_ID = AdditionMain.identifierOf("path_speed");

    public LivingEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void damageBlockProjectileMixin(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        if (!this.level().isClientSide() && source.is(DamageTypeTags.IS_PROJECTILE) && !this.isInvulnerableTo(source) && ((LivingEntity) (Object) this).isAlive()
                && ChainmailUtil.tryBlockProjectile((LivingEntity) (Object) this)) {
            info.setReturnValue(false);
        }
    }

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float damageReduceProjectileMixin(float amount, @Local(argsOnly = true) DamageSource source) {
        if (!this.level().isClientSide() && source.is(DamageTypeTags.IS_PROJECTILE)) {
            return amount * ChainmailUtil.getProjectileDamageMultiplier((LivingEntity) (Object) this);
        }
        return amount;
    }

    @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hurtCurrentlyUsedShield(F)V"))
    private void damageMixin(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        if (!source.is(DamageTypeTags.IS_PROJECTILE) && source.getDirectEntity() instanceof LivingEntity attacker && source.getSourcePosition() != null
                && ShieldUtil.isParrying((LivingEntity) (Object) this, source.getSourcePosition())) {
            ShieldUtil.parryAttacker((LivingEntity) (Object) this, attacker);
            return;
        }
        if (!source.is(DamageTypeTags.IS_PROJECTILE) && amount > 1.0f && source.getDirectEntity() != null && source.getDirectEntity() instanceof LivingEntity
                && !((LivingEntity) source.getDirectEntity()).canDisableShield() && AdditionMain.CONFIG.shield_blocking_cooldown != 0) {
            if ((Object) this instanceof Player) {
                ((Player) (Object) this).getCooldowns().addCooldown(this.getUseItem().getItem(), AdditionMain.CONFIG.shield_blocking_cooldown);
            }
            this.stopUsingItem();
        }
    }

    @Inject(method = "hurt", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;noActionTime:I", ordinal = 0), cancellable = true)
    private void damageSpikeMixin(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        if (AdditionMain.CONFIG.chainmail_spike_protection && (source.equals(this.damageSources().cactus()) || source.equals(this.damageSources().sweetBerryBush()))
                && ChainmailUtil.wearsChainmail((LivingEntity) (Object) this)) {
            info.setReturnValue(false);
        }
    }

    @Inject(method = "doHurtEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private void damageEquipmentMixin(DamageSource source, float amount, EquipmentSlot[] slots, CallbackInfo info, @Local ItemStack itemStack) {
        if (!((Object) this instanceof Player playerEntity && playerEntity.hasInfiniteMaterials())) {
            ChainmailUtil.damageLining((LivingEntity) (Object) this, itemStack, (int) Math.max(1.0F, amount / 4.0F));
        }
    }

    @Inject(method = "onChangedBlock", at = @At("TAIL"))
    protected void applyMovementEffectsMixin(ServerLevel world, BlockPos pos, CallbackInfo info) {
        if (AdditionMain.CONFIG.path_block_speed_boost > 0.00D) {
            AttributeInstance entityAttributeInstance = ((LivingEntity) (Object) this).getAttribute(Attributes.MOVEMENT_SPEED);
            if (entityAttributeInstance != null) {
                if (this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).is(AdditionMain.PATH_BLOCKS)) {
                    if (entityAttributeInstance.getModifier(PATH_BOOST_ID) == null) {
                        entityAttributeInstance
                                .addTransientModifier(new AttributeModifier(PATH_BOOST_ID, (double) AdditionMain.CONFIG.path_block_speed_boost, AttributeModifier.Operation.ADD_VALUE));
                    }
                } else {
                    if (entityAttributeInstance.getModifier(PATH_BOOST_ID) != null) {
                        entityAttributeInstance.removeModifier(PATH_BOOST_ID);
                    }
                }
            }
        }
    }

    @Inject(method = "dropFromLootTable", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;JLjava/util/function/Consumer;)V"), cancellable = true, locals = LocalCapture.CAPTURE_FAILSOFT)
    protected void dropLootMixin(DamageSource source, boolean causedByPlayer, CallbackInfo info, ResourceKey<LootTable> registryKey, LootTable lootTable, LootParams.Builder builder,
                                 LootParams lootContextParameterSet) {
        if (this instanceof PassiveAgeAccess passiveAgeAccess && (passiveAgeAccess.isImmature() || ((Object) this instanceof AgeableMob passiveEntity && passiveEntity.isBaby()))) {
            ObjectArrayList<ItemStack> objectArrayList = lootTable.getRandomItems(lootContextParameterSet);

            float lootingChance = 0.5F;

            if (causedByPlayer && source.getDirectEntity() != null && source.getDirectEntity() instanceof LivingEntity livingEntity) {
                Optional<Holder<Enchantment>> optional = livingEntity.getMainHandItem().getEnchantments().keySet().stream()
                        .filter(entry -> entry.is(Enchantments.LOOTING.location())).findFirst();
                if (optional.isPresent()) {
                    lootingChance += 0.15F * EnchantmentHelper.getItemEnchantmentLevel(optional.get(), livingEntity.getMainHandItem());
                }
            }

            for (ItemStack itemStack : objectArrayList) {
                if (itemStack.getCount() == 0) {
                    continue;
                }
                if (this.level().getRandom().nextFloat() > lootingChance) {
                    continue;
                }
                itemStack.setCount(itemStack.getCount() / 2);

                this.spawnAtLocation(itemStack);
            }
            info.cancel();
        }

    }

    @Inject(method = "die", at = @At("HEAD"))
    private void onDeathMixin(DamageSource damageSource, CallbackInfo info) {
        if ((Object) this instanceof Mob mobEntity && AdditionMain.ENTITY_EXPERIENCE_MAP.containsKey(mobEntity.getType())) {
            ((MobEntityAccess) mobEntity).setExperiencePoints(AdditionMain.ENTITY_EXPERIENCE_MAP.get(mobEntity.getType()));
        }
    }

    @Inject(method = "handleOnClimbable", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSuppressingSlidingDownLadder()Z", shift = Shift.AFTER), locals = LocalCapture.CAPTURE_FAILSOFT, cancellable = true)
    private void applyClimbingSpeedMixin(Vec3 motion, CallbackInfoReturnable<Vec3> info, float f, double d, double e, double g) {
        if (AdditionMain.CONFIG.ladder_climb_speeding && !isSuppressingSlidingDownLadder()) {
            if (this.getXRot() >= 90.0f) {
                info.setReturnValue(new Vec3(d, g - 0.25f, e));
            }
        }

    }

    @ModifyVariable(method = "updateFallFlying", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/entity/LivingEntity;getSharedFlag(I)Z"), ordinal = 0)
    private boolean tickFallFlyingMixin(boolean original) {
        if (AdditionMain.CONFIG.disable_elytra_underwater && this.isUnderWater()) {
            return false;
        }
        return original;
    }

    @Override
    public ProjectileDeflection deflection(Projectile projectile) {
        if (ShieldUtil.canParry((LivingEntity) (Object) this, projectile)) {
            return ShieldUtil.PARRY;
        }
        return super.deflection(projectile);
    }

    @Override
    public boolean startRiding(Entity entity) {
        if (AdditionMain.CONFIG.start_riding_fall_damage) {
            this.causeFallDamage(this.fallDistance, 1.0f, this.damageSources().fall());
        }
        return super.startRiding(entity);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writeCustomDataToNbtMixin(CompoundTag nbt, CallbackInfo info) {
        if (!this.stuckArrowStacks.isEmpty()) {
            ListTag nbtList = new ListTag();
            for (ItemStack stack : this.stuckArrowStacks) {
                nbtList.add(stack.save(this.registryAccess()));
            }
            nbt.put("StuckArrowStacks", nbtList);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readCustomDataFromNbtMixin(CompoundTag nbt, CallbackInfo info) {
        this.stuckArrowStacks.clear();
        ListTag nbtList = nbt.getList("StuckArrowStacks", Tag.TAG_COMPOUND);
        for (int i = 0; i < nbtList.size(); i++) {
            ItemStack.parse(this.registryAccess(), nbtList.get(i)).ifPresent(this.stuckArrowStacks::add);
        }
    }

    @Inject(method = "dropAllDeathLoot", at = @At("TAIL"))
    private void dropMixin(ServerLevel world, DamageSource damageSource, CallbackInfo info) {
        if (world.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            for (ItemStack stack : this.stuckArrowStacks) {
                this.spawnAtLocation(stack);
            }
        }
        this.stuckArrowStacks.clear();
    }

    @Override
    public void addStuckArrowStack(ItemStack stack) {
        if (this.stuckArrowStacks.size() < MAX_STUCK_ARROW_STACKS) {
            this.stuckArrowStacks.add(stack);
        }
    }

    @Override
    public void setLastAttackedTime(int time) {
        this.lastHurtByMobTimestamp = time;
    }

    @Shadow
    public void stopUsingItem() {
    }

    @Shadow
    public ItemStack getUseItem() {
        return null;
    }

    @Shadow
    public boolean isSuppressingSlidingDownLadder() {
        return this.isShiftKeyDown();
    }

}
