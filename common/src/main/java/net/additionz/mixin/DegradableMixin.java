package net.additionz.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChangeOverTimeBlock;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(ChangeOverTimeBlock.class)
public interface DegradableMixin {

    @ModifyConstant(method = "changeOverTime", constant = @Constant(floatValue = 0.05688889f, ordinal = 1))
    default public float tickDegradationModifyMixin(float original, BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (AdditionMain.CONFIG.fast_oxidization) {
            boolean hasFire = false;
            boolean hasWater = false;
            for (int i = 0; i < AdditionMain.DIRECTIONS.size(); i++) {
                if (world.getBlockState(pos.relative(AdditionMain.DIRECTIONS.get(i))).is(BlockTags.FIRE) || world.getBlockState(pos.relative(AdditionMain.DIRECTIONS.get(i))).is(Blocks.LAVA)) {
                    hasFire = true;
                }
                if (world.getBlockState(pos.relative(AdditionMain.DIRECTIONS.get(i))).is(Blocks.WATER)) {
                    hasWater = true;
                }
                if (hasFire && hasWater) {
                    break;
                }
            }

            if (hasFire && hasWater && random.nextFloat() < 0.7F) {
                getNextState(state, world, pos, random);
            }
        }
        return original;
    }

    @Shadow
    default public Optional<BlockState> getNextState(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        return null;
    }

}
