package net.additionz.mixin;

import net.additionz.AdditionMain;
import net.additionz.access.StuckArrowAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mixin(AbstractArrow.class)
public abstract class PersistentProjectileEntityMixin {

    @Shadow
    protected abstract boolean isInGround();

    @Shadow
    protected abstract void setInGround(boolean inGround);
    @Shadow
    private int life;

    @Shadow
    protected abstract ItemStack getPickupItem();

    @Unique
    private int blockPierceLevel;
    @Unique
    private boolean isPearcing = false;
    @Unique
    private List<BlockPos> piercedBlockPosList = new ArrayList<BlockPos>();

    //Lnet/minecraft/entity/projectile/PersistentProjectileEntity;<init>(Lnet/minecraft/entity/EntityType;DDDLnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)V
    @Inject(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"))
    protected void PersistentProjectileEntityInitMixin(EntityType<? extends AbstractArrow> type, LivingEntity owner, Level world, ItemStack stack, @Nullable ItemStack shotFrom,
                                                       CallbackInfo info) {
        if (AdditionMain.CONFIG.block_pierce_enchantment && shotFrom != null) {
            Optional<Holder<Enchantment>> optional = shotFrom.getEnchantments().keySet().stream().filter(entry -> entry.is(AdditionMain.BLOCK_PIERCE))
                    .findFirst();
            if (optional.isPresent() && !optional.isEmpty()) {
                this.blockPierceLevel = EnchantmentHelper.getItemEnchantmentLevel(optional.get(), shotFrom);
            }
            this.isPearcing = this.blockPierceLevel > 0;
        }
    }

    @Inject(method = "onHitEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setArrowCount(I)V"))
    private void onEntityHitMixin(EntityHitResult entityHitResult, CallbackInfo info) {
        AbstractArrow projectile = (AbstractArrow) (Object) this;
        if (AdditionMain.CONFIG.arrow_retrieval_chance > 0.0F && projectile.pickup == AbstractArrow.Pickup.ALLOWED
                && entityHitResult.getEntity() instanceof LivingEntity livingEntity && !(livingEntity instanceof Player)
                && projectile.level().getRandom().nextFloat() < AdditionMain.CONFIG.arrow_retrieval_chance) {
            ((StuckArrowAccess) livingEntity).addStuckArrowStack(this.getPickupItem().copyWithCount(1));
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writeCustomDataToNbtMixin(ValueOutput nbt, CallbackInfo info) {
        nbt.putInt("BlockPierceLevel", this.blockPierceLevel);
        nbt.putInt("PiercedBlockCount", this.piercedBlockPosList.size());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readCustomDataFromNbtMixin(ValueInput nbt, CallbackInfo info) {
        this.blockPierceLevel = nbt.getIntOr("BlockPierceLevel", 0);
        int piercedBlockCount = nbt.getIntOr("PiercedBlockCount", 0);
        this.piercedBlockPosList = new ArrayList<BlockPos>();
        for (int i = 0; i < piercedBlockCount; i++) {
            this.piercedBlockPosList.add(new BlockPos(0, i, 0));
        }
        this.isPearcing = this.blockPierceLevel > piercedBlockCount;

    }

    @Inject(method = "onHitBlock", at = @At("HEAD"), cancellable = true)
    protected void onBlockHitMixin(BlockHitResult blockHitResult, CallbackInfo info) {
        if (!((AbstractArrow) (Object) this).level().isClientSide() && this.isPearcing)
            info.cancel();
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;isInWaterOrRain()Z"))
    private void tickMixin(CallbackInfo info) {
        if (!((AbstractArrow) (Object) this).level().isClientSide() && this.isPearcing) {
            Vec3 vec3d = ((AbstractArrow) (Object) this).getDeltaMovement();
            Vec3 pos = ((AbstractArrow) (Object) this).position();
            if ((int) Math.round(vec3d.length()) <= this.blockPierceLevel + 1)
                for (int i = 0; i < 100; i++) {
                    vec3d = vec3d.scale(1.05D);
                    if ((int) Math.round(vec3d.length()) > this.blockPierceLevel + 1)
                        break;
                }
            Vec3 futurePos = ((AbstractArrow) (Object) this).position().add(vec3d);

            int distance = (int) Math.round(vec3d.length());

            checkFutureBlocks(pos, futurePos, distance);

            if (this.piercedBlockPosList.size() < this.blockPierceLevel + 1 && !((AbstractArrow) (Object) this).level().getBlockState(BlockPos.containing(futurePos)).isAir()) {
                Vec3 futureFuturePos = futurePos.add(vec3d);
                checkFutureBlocks(futurePos, futureFuturePos, distance);
            }

            if (this.piercedBlockPosList.size() >= this.blockPierceLevel + 1) {
                this.isPearcing = false;
            } else if (this.isInGround())
                this.setInGround(false);
        }

    }

    // Not called when shooting arrow
    // @Inject(method = "applyEnchantmentEffects", at = @At("HEAD"), cancellable = true)
    // private void applyEnchantmentEffectsMixin(LivingEntity entity, float damageModifier, CallbackInfo info) {
    // Optional<RegistryEntry<Enchantment>> optional = entity.getActiveItem().getEnchantments().getEnchantments().stream()
    // .filter(entry -> entry.matchesId(AdditionMain.BLOCK_PIERCE_ENCHANTMENT.getRegistry())).findFirst();
    // if (optional.isPresent() && !optional.isEmpty()) {
    // if (this.blockPierceLevel == EnchantmentHelper.getLevel(optional.get(), entity.getActiveItem()))
    // this.isPearcing = false;
    // }
    // }

    // private void checkFutureBlocks(Vec3d pos, Vec3d futurePos, int distance) {
    // BlockPos oldPos = null;
    // for (int i = 1; i <= distance; i++) {

    // BlockPos blockPos = new BlockPos(pos.lerp(futurePos, 1.0D / distance * i));
    // if (!((PersistentProjectileEntity) (Object) this).world.getBlockState(blockPos).isAir() && !this.piercedBlockPosList.contains(blockPos))
    // this.piercedBlockPosList.add(blockPos);

    // if (oldPos != null && this.piercedBlockPosList.size() >= this.blockPierceLevel + 1 && ((PersistentProjectileEntity) (Object) this).world.getBlockState(oldPos).isAir()) {

    // ((PersistentProjectileEntity) (Object) this).setPos(oldPos.getX(), oldPos.getY(), oldPos.getZ());

    // System.out.println(((PersistentProjectileEntity) (Object) this).getPos());
    // break;
    // }
    // oldPos = blockPos;
    // }
    // }

    private void checkFutureBlocks(Vec3 pos, Vec3 futurePos, int distance) {
        // BlockPos oldPos = null;
        ArrayList<Vec3> oldPosList = new ArrayList<>();
        for (int i = 1; i <= distance; i++) {
            // System.out.println("OKAY: " + (1.0D / distance * i) + " : " + (distance * i));

            // BlockPos blockPos = new BlockPos(pos.lerp(futurePos, 1.0D / distance * i));
            Vec3 differentPos = pos.lerp(futurePos, 1.0D / distance * i);
            BlockPos blockPos = BlockPos.containing(differentPos.x(), differentPos.y(), differentPos.z());

            // if (!((PersistentProjectileEntity) (Object) this).world.getBlockState(blockPos).isAir() && !this.piercedBlockPosList.contains(blockPos))
            // this.piercedBlockPosList.add(blockPos);
            if (!((AbstractArrow) (Object) this).level().getBlockState(blockPos).isAir() && !this.piercedBlockPosList.contains(blockPos))
                this.piercedBlockPosList.add(blockPos);

            if (!oldPosList.contains(differentPos)) {
                oldPosList.add(differentPos);
            }
            // oldPos = blockPos;
            // oldPos = differentPos;
        }
        if (!oldPosList.isEmpty() && this.piercedBlockPosList.size() >= this.blockPierceLevel + 1
                && !((AbstractArrow) (Object) this).level().getBlockState(BlockPos.containing(futurePos)).isAir()) {
            for (int i = 0; i < oldPosList.size(); i++) {
                BlockPos newPos = BlockPos.containing(oldPosList.get(i));
                if (((AbstractArrow) (Object) this).level().getBlockState(newPos).isAir()) {
                    // System.out.println("B: " + ((PersistentProjectileEntity) (Object) this).getPos());
                    ((AbstractArrow) (Object) this).setPosRaw(oldPosList.get(i).x(), oldPosList.get(i).y(), oldPosList.get(i).z());
                    // System.out.println("A: " + ((PersistentProjectileEntity) (Object) this).getPos());
                    break;
                }
            }

            // && ((PersistentProjectileEntity) (Object) this).world.getBlockState(new BlockPos(oldPos)).isAir()

            // System.out.println(
            // "OKAY: " + blockPos + " : " + oldPos + " : " + ((PersistentProjectileEntity) (Object) this).world.getTime() + " : " + ((PersistentProjectileEntity) (Object) this).getPos());

            // System.out.println(
            // "AFTER: " + blockPos + " : " + oldPos + " : " + ((PersistentProjectileEntity) (Object) this).world.getTime() + " : " + ((PersistentProjectileEntity) (Object) this).getPos());
            // // ((PersistentProjectileEntity) (Object) this).teleport(oldPos.getX(), oldPos.getY(), oldPos.getZ());
            // break;
        }
    }
}
