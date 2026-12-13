package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import net.additionz.AdditionMain;
import net.additionz.access.WorldAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.NaturalSpawner.SpawnPredicate;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;

@Mixin(NaturalSpawner.class)
public class SpawnHelperMixin {

    @Inject(method = "spawnCategoryForPosition(Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/NaturalSpawner$SpawnPredicate;Lnet/minecraft/world/level/NaturalSpawner$AfterSpawnCallback;)V", at = @At("HEAD"))
    private static void spawnEntitiesInChunkStartMixin(MobCategory group, ServerLevel world, ChunkAccess chunk, BlockPos pos, SpawnPredicate checker, NaturalSpawner.AfterSpawnCallback runner, CallbackInfo info) {
        if (group.isPersistent() && AdditionMain.CONFIG.passive_entity_group_spawn) {
            ((WorldAccess) world).setLastSpawnBlockPos(null);
            ((WorldAccess) world).setLastSpawnEntityType(null);
        }
    }

    @Inject(method = "spawnCategoryForPosition(Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/NaturalSpawner$SpawnPredicate;Lnet/minecraft/world/level/NaturalSpawner$AfterSpawnCallback;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)V"), locals = LocalCapture.CAPTURE_FAILSOFT)
    private static void spawnEntitiesInChunkMixin(MobCategory group, ServerLevel world, ChunkAccess chunk, BlockPos pos, SpawnPredicate checker, NaturalSpawner.AfterSpawnCallback runner, CallbackInfo info,
            StructureManager structureAccessor, ChunkGenerator chunkGenerator, int i, BlockState blockState, BlockPos.MutableBlockPos mutable, int j, int k, int l, int m, int n,
            MobSpawnSettings.SpawnerData spawnEntry, SpawnGroupData entityData, int o, int p, int q, double d, double e, Player playerEntity, double f, Mob mobEntity) {
        if (group.isPersistent() && AdditionMain.CONFIG.passive_entity_group_spawn) {
            ((WorldAccess) world).setLastSpawnBlockPos(mobEntity.blockPosition());
        }
    }

    @Inject(method = "spawnCategoryForPosition(Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/NaturalSpawner$SpawnPredicate;Lnet/minecraft/world/level/NaturalSpawner$AfterSpawnCallback;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/NaturalSpawner;isValidSpawnPostitionForType(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/MobCategory;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/biome/MobSpawnSettings$SpawnerData;Lnet/minecraft/core/BlockPos$MutableBlockPos;D)Z"), locals = LocalCapture.CAPTURE_FAILSOFT)
    private static void spawnEntitiesInChunkMixin(MobCategory group, ServerLevel world, ChunkAccess chunk, BlockPos pos, SpawnPredicate checker, NaturalSpawner.AfterSpawnCallback runner, CallbackInfo info,
            StructureManager structureAccessor, ChunkGenerator chunkGenerator, int i, BlockState blockState, BlockPos.MutableBlockPos mutable, int j, int k, int l, int m, int n,
            MobSpawnSettings.SpawnerData spawnEntry, SpawnGroupData entityData, int o, int p, int q) {
        if (group.isPersistent() && AdditionMain.CONFIG.passive_entity_group_spawn ) {
            if (((WorldAccess) world).getLastSpawnEntityType() == null || !((WorldAccess) world).getLastSpawnEntityType().equals(spawnEntry.type())) {
                ((WorldAccess) world).setLastSpawnBlockPos(null);
                ((WorldAccess) world).setLastSpawnEntityType(spawnEntry.type());
            } else if (p < spawnEntry.count().minInclusive() && q == o - 1 && ((WorldAccess) world).getLastSpawnBlockPos() != null) {
                Mob mobEntity2 = SpawnHelperMixin.getMobForSpawn(world, spawnEntry.type());
                if (mobEntity2 != null && !AdditionMain.CONFIG.passive_entity_group_spawn_exclude.contains(mobEntity2.getType().toString().replace("entity.", "").replace(".", ":")) ) {
                    mobEntity2.snapTo(((WorldAccess) world).getLastSpawnBlockPos(), world.getRandom().nextFloat() * 360.0F, 0.0F);
                    mobEntity2.finalizeSpawn(world, world.getCurrentDifficultyAt(mobEntity2.blockPosition()), EntitySpawnReason.NATURAL, entityData);
                    world.addFreshEntityWithPassengers(mobEntity2);
                }
            }

        }
    }

    @Shadow
    private static Mob getMobForSpawn(ServerLevel world, EntityType<?> type) {
        return null;
    }

}
