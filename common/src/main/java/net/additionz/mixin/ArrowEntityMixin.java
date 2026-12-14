package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

@Mixin(Arrow.class)
public abstract class ArrowEntityMixin extends AbstractArrow {

    public ArrowEntityMixin(EntityType<? extends AbstractArrow> entityType, Level world) {
        super(entityType, world);
    }

    @Override
    protected void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);

        if (!this.level().isClientSide() && AdditionMain.CONFIG.flame_arrow_burn && this.isOnFire()) {
            BlockPos blockPos2 = blockHitResult.getBlockPos().relative(blockHitResult.getDirection());
            if (BaseFireBlock.canBePlacedAt(this.level(), blockPos2, this.getDirection())) {
                BlockState blockState2 = BaseFireBlock.getState(this.level(), blockPos2);
                this.level().setBlock(blockPos2, blockState2, Block.UPDATE_ALL | Block.UPDATE_IMMEDIATE);
            }
        }
    }

}
