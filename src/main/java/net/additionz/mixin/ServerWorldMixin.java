package net.additionz.mixin;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import net.additionz.AdditionMain;
import net.additionz.access.WorldAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.WritableLevelData;

@Mixin(ServerLevel.class)
public abstract class ServerWorldMixin extends Level implements WorldAccess {

    @Nullable
    @Unique
    private EntityType<?> lastSpawnedEntityType = null;

    @Nullable
    @Unique
    private BlockPos lastSpawnedBlockPos = null;

    public ServerWorldMixin(WritableLevelData properties, ResourceKey<Level> registryRef, RegistryAccess registryManager, Holder<DimensionType> dimensionEntry,
            Supplier<ProfilerFiller> profiler, boolean isClient, boolean debugWorld, long biomeAccess, int maxChainedNeighborUpdates) {
        super(properties, registryRef, registryManager, dimensionEntry, profiler, isClient, debugWorld, biomeAccess, maxChainedNeighborUpdates);
    }

    @Inject(method = "tickPrecipitation", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/level/biome/Biome;shouldSnow(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"), locals = LocalCapture.CAPTURE_FAILSOFT)
    private void tickIceAndSnowMixin(BlockPos pos, CallbackInfo info, BlockPos blockPos, BlockPos blockPos2, Biome biome, int i) {
        if (AdditionMain.CONFIG.snow_under_trees && !biome.warmEnoughToRain(blockPos)) {
            BlockPos underLeavesBlockPos = this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos);
            if (this.random.nextInt(3) == 0 && biome.shouldSnow(this, underLeavesBlockPos)) {
                this.setBlockAndUpdate(underLeavesBlockPos, Blocks.SNOW.defaultBlockState());
            }
            if (this.getBlockState(blockPos2).is(BlockTags.LEAVES)) {
                for (int u = 2; u < 14; u++) {
                    if (this.getBlockState(blockPos.below(u)).isRedstoneConductor(this, blockPos.below(u)) && !this.getBlockState(blockPos.below(u)).is(BlockTags.LEAVES)) {
                        break;
                    }
                    if (this.getBlockState(blockPos.below(u)).isAir() && this.getBlockState(blockPos.below(u + 1)).is(BlockTags.LEAVES) && biome.shouldSnow(this, blockPos.below(u))) {
                        this.setBlockAndUpdate(blockPos.below(u), Blocks.SNOW.defaultBlockState());
                        break;
                    }
                }
            }
        }
    }

    @Override
    public void setLastSpawnEntityType(EntityType<?> type) {
        this.lastSpawnedEntityType = type;
    }

    @Override
    public void setLastSpawnBlockPos(@Nullable BlockPos pos) {
        this.lastSpawnedBlockPos = pos;
    }

    @Override
    public @Nullable EntityType<?> getLastSpawnEntityType() {
        return this.lastSpawnedEntityType;
    }

    @Override
    public @Nullable BlockPos getLastSpawnBlockPos() {
        return this.lastSpawnedBlockPos;
    }
}
