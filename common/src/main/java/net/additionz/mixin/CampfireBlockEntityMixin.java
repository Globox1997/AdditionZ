package net.additionz.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = CampfireBlockEntity.class, priority = 1001)
public abstract class CampfireBlockEntityMixin {

    @Unique
    private int rainBurnTime = 0;

    @Inject(method = "cookTick", at = @At("TAIL"))
    private static void litServerTickMixin(ServerLevel world, BlockPos pos, BlockState state, CampfireBlockEntity campfire, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> recipeCache, CallbackInfo info) {
        if (world.getGameTime() % 20 == 0 && AdditionMain.CONFIG.campfire_rain_extinguish != 0 && world.isRaining() && world.canSeeSky(pos)) {
            ((CampfireBlockEntityMixin) (Object) campfire).rainBurnTime++;
            if (((CampfireBlockEntityMixin) (Object) campfire).rainBurnTime > AdditionMain.CONFIG.campfire_rain_extinguish
                    && world.getRandom().nextInt(AdditionMain.CONFIG.campfire_rain_extinguish) == 0) {
                CampfireBlock.douse(null, world, pos, state);
                world.setBlock(pos, state.setValue(CampfireBlock.LIT, false), Block.UPDATE_ALL | Block.UPDATE_IMMEDIATE);
            }
        }
    }

    @Inject(method = "cooldownTick", at = @At("TAIL"))
    private static void unlitServerTickMixin(Level world, BlockPos pos, BlockState state, CampfireBlockEntity campfire, CallbackInfo info) {
        if (AdditionMain.CONFIG.campfire_rain_extinguish != 0 && ((CampfireBlockEntityMixin) (Object) campfire).rainBurnTime > 0) {
            ((CampfireBlockEntityMixin) (Object) campfire).rainBurnTime = 0;
        }
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    protected void readNbt(ValueInput nbt, CallbackInfo info) {
        this.rainBurnTime = nbt.getIntOr("RainBurnTime", 0);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    protected void writeNbtMixin(ValueOutput nbt, CallbackInfo info) {
        nbt.putInt("RainBurnTime", this.rainBurnTime);
    }
}
