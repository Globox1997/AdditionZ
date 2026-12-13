package net.additionz.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.phys.BlockHitResult;

@Mixin(SpectralArrow.class)
public abstract class SpectralArrowEntityMixin extends AbstractArrow {

    @Unique
    @Nullable
    private BlockPos lightPos = null;

    public SpectralArrowEntityMixin(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void readCustomDataFromNbtMixin(ValueInput nbt, CallbackInfo info) {
        if (nbt.getInt("LightPosX").isPresent())
            this.lightPos = new BlockPos(nbt.getIntOr("LightPosX", 0), nbt.getIntOr("LightPosY", 0), nbt.getIntOr("LightPosZ", 0));
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void writeCustomDataToNbtMixin(ValueOutput nbt, CallbackInfo info) {
        if (this.lightPos != null) {
            nbt.putInt("LightPosX", this.lightPos.getX());
            nbt.putInt("LightPosY", this.lightPos.getY());
            nbt.putInt("LightPosZ", this.lightPos.getZ());
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tickMixin(CallbackInfo info) {
        if (!this.level().isClientSide() && this.lightPos != null && !this.isInGround() && this.level().getBlockState(this.lightPos).is(Blocks.LIGHT)) {
            this.level().setBlockAndUpdate(this.lightPos, Blocks.AIR.defaultBlockState());
            this.lightPos = null;
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        if (!this.level().isClientSide() && AdditionMain.CONFIG.spectral_arrow_light && this.level().getBlockState(this.blockPosition()).isAir()) {
            this.lightPos = this.blockPosition();
            this.level().setBlockAndUpdate(this.blockPosition(), Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 10));
        }

    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide() && lightPos != null && this.level().getBlockState(this.lightPos).is(Blocks.LIGHT))
            this.level().setBlockAndUpdate(this.lightPos, Blocks.AIR.defaultBlockState());

        super.remove(reason);
    }

}
