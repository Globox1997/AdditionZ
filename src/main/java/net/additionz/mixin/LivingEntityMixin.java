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
import net.minecraft.entity.ProjectileDeflection;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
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
    private int lastAttackedTime;

    @Unique
    private static final Identifier PATH_BOOST_ID = AdditionMain.identifierOf("path_speed");

    public LivingEntityMixin(EntityType<?> type, World world) {
        super(type, world);
    }

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void damageBlockProjectileMixin(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        if (!this.getWorld().isClient() && source.isIn(DamageTypeTags.IS_PROJECTILE) && !this.isInvulnerableTo(source) && ((LivingEntity) (Object) this).isAlive()
                && ChainmailUtil.tryBlockProjectile((LivingEntity) (Object) this)) {
            info.setReturnValue(false);
        }
    }

    @ModifyVariable(method = "damage", at = @At("HEAD"), argsOnly = true)
    private float damageReduceProjectileMixin(float amount, @Local(argsOnly = true) DamageSource source) {
        if (!this.getWorld().isClient() && source.isIn(DamageTypeTags.IS_PROJECTILE)) {
            return amount * ChainmailUtil.getProjectileDamageMultiplier((LivingEntity) (Object) this);
        }
        return amount;
    }

    @Inject(method = "damage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;damageShield(F)V"))
    private void damageMixin(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        if (!source.isIn(DamageTypeTags.IS_PROJECTILE) && source.getSource() instanceof LivingEntity attacker && source.getPosition() != null
                && ShieldUtil.isParrying((LivingEntity) (Object) this, source.getPosition())) {
            ShieldUtil.parryAttacker((LivingEntity) (Object) this, attacker);
            return;
        }
        if (!source.isIn(DamageTypeTags.IS_PROJECTILE) && amount > 1.0f && source.getSource() != null && source.getSource() instanceof LivingEntity
                && !((LivingEntity) source.getSource()).disablesShield() && AdditionMain.CONFIG.shield_blocking_cooldown != 0) {
            if ((Object) this instanceof PlayerEntity) {
                ((PlayerEntity) (Object) this).getItemCooldownManager().set(this.getActiveItem().getItem(), AdditionMain.CONFIG.shield_blocking_cooldown);
            }
            this.clearActiveItem();
        }
    }

    @Inject(method = "damage", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/LivingEntity;despawnCounter:I", ordinal = 0), cancellable = true)
    private void damageSpikeMixin(DamageSource source, float amount, CallbackInfoReturnable<Boolean> info) {
        if (AdditionMain.CONFIG.chainmail_spike_protection && (source.equals(this.getDamageSources().cactus()) || source.equals(this.getDamageSources().sweetBerryBush()))
                && ChainmailUtil.wearsChainmail((LivingEntity) (Object) this)) {
            info.setReturnValue(false);
        }
    }

    @Inject(method = "damageEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;damage(ILnet/minecraft/entity/LivingEntity;Lnet/minecraft/entity/EquipmentSlot;)V"))
    private void damageEquipmentMixin(DamageSource source, float amount, EquipmentSlot[] slots, CallbackInfo info, @Local ItemStack itemStack) {
        if (!((Object) this instanceof PlayerEntity playerEntity && playerEntity.isInCreativeMode())) {
            ChainmailUtil.damageLining((LivingEntity) (Object) this, itemStack, (int) Math.max(1.0F, amount / 4.0F));
        }
    }

    @Inject(method = "applyMovementEffects", at = @At("TAIL"))
    protected void applyMovementEffectsMixin(ServerWorld world, BlockPos pos, CallbackInfo info) {
        if (AdditionMain.CONFIG.path_block_speed_boost > 0.00D) {
            EntityAttributeInstance entityAttributeInstance = ((LivingEntity) (Object) this).getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            if (entityAttributeInstance != null) {
                if (this.getWorld().getBlockState(this.getVelocityAffectingPos()).isIn(AdditionMain.PATH_BLOCKS)) {
                    if (entityAttributeInstance.getModifier(PATH_BOOST_ID) == null) {
                        entityAttributeInstance
                                .addTemporaryModifier(new EntityAttributeModifier(PATH_BOOST_ID, (double) AdditionMain.CONFIG.path_block_speed_boost, EntityAttributeModifier.Operation.ADD_VALUE));
                    }
                } else {
                    if (entityAttributeInstance.getModifier(PATH_BOOST_ID) != null) {
                        entityAttributeInstance.removeModifier(PATH_BOOST_ID);
                    }
                }
            }
        }
    }

    @Inject(method = "dropLoot", at = @At(value = "INVOKE", target = "Lnet/minecraft/loot/LootTable;generateLoot(Lnet/minecraft/loot/context/LootContextParameterSet;JLjava/util/function/Consumer;)V"), cancellable = true, locals = LocalCapture.CAPTURE_FAILSOFT)
    protected void dropLootMixin(DamageSource source, boolean causedByPlayer, CallbackInfo info, RegistryKey<LootTable> registryKey, LootTable lootTable, LootContextParameterSet.Builder builder,
                                 LootContextParameterSet lootContextParameterSet) {
        if (this instanceof PassiveAgeAccess passiveAgeAccess && (passiveAgeAccess.isImmature() || ((Object) this instanceof PassiveEntity passiveEntity && passiveEntity.isBaby()))) {
            ObjectArrayList<ItemStack> objectArrayList = lootTable.generateLoot(lootContextParameterSet);

            float lootingChance = 0.5F;

            if (causedByPlayer && source.getSource() != null && source.getSource() instanceof LivingEntity livingEntity) {
                Optional<RegistryEntry<Enchantment>> optional = livingEntity.getMainHandStack().getEnchantments().getEnchantments().stream()
                        .filter(entry -> entry.matchesId(Enchantments.LOOTING.getValue())).findFirst();
                if (optional.isPresent()) {
                    lootingChance += 0.15F * EnchantmentHelper.getLevel(optional.get(), livingEntity.getMainHandStack());
                }
            }

            for (ItemStack itemStack : objectArrayList) {
                if (itemStack.getCount() == 0) {
                    continue;
                }
                if (this.getWorld().getRandom().nextFloat() > lootingChance) {
                    continue;
                }
                itemStack.setCount(itemStack.getCount() / 2);

                this.dropStack(itemStack);
            }
            info.cancel();
        }

    }

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void onDeathMixin(DamageSource damageSource, CallbackInfo info) {
        if ((Object) this instanceof MobEntity mobEntity && AdditionMain.ENTITY_EXPERIENCE_MAP.containsKey(mobEntity.getType())) {
            ((MobEntityAccess) mobEntity).setExperiencePoints(AdditionMain.ENTITY_EXPERIENCE_MAP.get(mobEntity.getType()));
        }
    }

    @Inject(method = "applyClimbingSpeed", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;isHoldingOntoLadder()Z", shift = Shift.AFTER), locals = LocalCapture.CAPTURE_FAILSOFT, cancellable = true)
    private void applyClimbingSpeedMixin(Vec3d motion, CallbackInfoReturnable<Vec3d> info, float f, double d, double e, double g) {
        if (AdditionMain.CONFIG.ladder_climb_speeding && !isHoldingOntoLadder()) {
            if (this.getPitch() >= 90.0f) {
                info.setReturnValue(new Vec3d(d, g - 0.25f, e));
            }
        }

    }

    @ModifyVariable(method = "tickFallFlying", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/entity/LivingEntity;getFlag(I)Z"), ordinal = 0)
    private boolean tickFallFlyingMixin(boolean original) {
        if (AdditionMain.CONFIG.disable_elytra_underwater && this.isSubmergedInWater()) {
            return false;
        }
        return original;
    }

    @Override
    public ProjectileDeflection getProjectileDeflection(ProjectileEntity projectile) {
        if (ShieldUtil.canParry((LivingEntity) (Object) this, projectile)) {
            return ShieldUtil.PARRY;
        }
        return super.getProjectileDeflection(projectile);
    }

    @Override
    public boolean startRiding(Entity entity) {
        if (AdditionMain.CONFIG.start_riding_fall_damage) {
            this.handleFallDamage(this.fallDistance, 1.0f, this.getDamageSources().fall());
        }
        return super.startRiding(entity);
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void writeCustomDataToNbtMixin(NbtCompound nbt, CallbackInfo info) {
        if (!this.stuckArrowStacks.isEmpty()) {
            NbtList nbtList = new NbtList();
            for (ItemStack stack : this.stuckArrowStacks) {
                nbtList.add(stack.encode(this.getRegistryManager()));
            }
            nbt.put("StuckArrowStacks", nbtList);
        }
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void readCustomDataFromNbtMixin(NbtCompound nbt, CallbackInfo info) {
        this.stuckArrowStacks.clear();
        NbtList nbtList = nbt.getList("StuckArrowStacks", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < nbtList.size(); i++) {
            ItemStack.fromNbt(this.getRegistryManager(), nbtList.get(i)).ifPresent(this.stuckArrowStacks::add);
        }
    }

    @Inject(method = "drop", at = @At("TAIL"))
    private void dropMixin(ServerWorld world, DamageSource damageSource, CallbackInfo info) {
        if (world.getGameRules().getBoolean(GameRules.DO_MOB_LOOT)) {
            for (ItemStack stack : this.stuckArrowStacks) {
                this.dropStack(stack);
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
        this.lastAttackedTime = time;
    }

    @Shadow
    public void clearActiveItem() {
    }

    @Shadow
    public ItemStack getActiveItem() {
        return null;
    }

    @Shadow
    public boolean isHoldingOntoLadder() {
        return this.isSneaking();
    }

}
