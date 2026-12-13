package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.PlayerRespawnLogic;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;

@Mixin(PlayerRespawnLogic.class)
public class SpawnLocatingMixin {

    @Inject(method = "getOverworldRespawnPos", at = @At("RETURN"), cancellable = true)
    private static void findOverworldSpawnMixin(ServerLevel world, int x, int z, CallbackInfoReturnable<BlockPos> info) {
        if (info.getReturnValue() != null && AdditionMain.CONFIG.spawn_not_on_leaves) {
            BlockPos spawnPos = info.getReturnValue();
            if (world.getBlockState(spawnPos.below()).is(BlockTags.LEAVES)) {
                for (int o = 2; o < 30; o++) {
                    if (world.getBlockState(spawnPos.below(o)).isAir() && world.getBlockState(spawnPos.below(o + 1)).isAir() && !world.getBlockState(spawnPos.below(o + 2)).isAir()
                            && !world.getBlockState(spawnPos.below(o + 2)).is(BlockTags.LEAVES) && world.getBlockState(spawnPos.below(o + 2)).getFluidState().isEmpty()) {
                        info.setReturnValue(spawnPos.below(o + 1));
                        return;
                    }
                }
                info.setReturnValue(null);
            }
        }
    }

}
