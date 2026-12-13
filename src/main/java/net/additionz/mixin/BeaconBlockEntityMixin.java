package net.additionz.mixin;

import java.util.Iterator;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import net.additionz.AdditionMain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin extends BlockEntity {

    @Unique
    private BannerPatternLayers bannerPatternsComponent = null;

    public BeaconBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "tick", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;updateBase(Lnet/minecraft/world/level/Level;III)I"))
    private static void tickMixin(Level world, BlockPos pos, BlockState state, BeaconBlockEntity blockEntity, CallbackInfo info) {
        if (!world.isClientSide() && AdditionMain.CONFIG.beacon_shield_pattern && world.getBlockEntity(pos) != null) {
            if (world.getBlockState(pos.above()).hasBlockEntity() && world.getBlockEntity(pos.above()) instanceof BannerBlockEntity bannerBlockEntity
                    && world.getBlockState(pos.above()).getBlock() instanceof AbstractBannerBlock) {

                if (((BeaconBlockEntityMixin) (Object) blockEntity).getPatternsComponent() == null
                        || !(((BeaconBlockEntityMixin) (Object) blockEntity).getPatternsComponent().equals(bannerBlockEntity.getPatterns()))) {
                    ((BeaconBlockEntityMixin) (Object) blockEntity).setPattersComponent(bannerBlockEntity.getPatterns());
                }
            } else if (((BeaconBlockEntityMixin) (Object) blockEntity).getPatternsComponent() != null) {
                ((BeaconBlockEntityMixin) (Object) blockEntity).setPattersComponent(null);
            }
        }
    }

    @Inject(method = "applyEffects", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;)Ljava/util/List;"), locals = LocalCapture.CAPTURE_FAILSOFT)
    private static void applyPlayerEffectsMixin(Level world, BlockPos pos, int beaconLevel, Holder<MobEffect> primaryEffect, Holder<MobEffect> secondaryEffect, CallbackInfo ci,
            double d, int i, int j, AABB box, List<Player> list) {
        if (AdditionMain.CONFIG.beacon_shield_pattern)
            if (world.getBlockEntity(pos) != null && ((BeaconBlockEntityMixin) (Object) world.getBlockEntity(pos)).getPatternsComponent() != null) {
                Iterator<Player> iterator = list.iterator();
                while (iterator.hasNext()) {
                    Player playerEntity = iterator.next();
                    boolean hasShieldWithPattern = false;
                    ItemStack itemStack = playerEntity.getMainHandItem();

                    for (int u = 0; u < 2; u++) {
                        if (u == 1) {
                            itemStack = playerEntity.getOffhandItem();
                        }
                        if (!itemStack.isEmpty() && itemStack.getItem() instanceof ShieldItem && getItemStackPatternListNbt(itemStack) != null
                                && getItemStackPatternListNbt(itemStack).equals(((BeaconBlockEntityMixin) (Object) world.getBlockEntity(pos)).getPatternsComponent())) {
                            hasShieldWithPattern = true;
                        }
                    }
                    if (!hasShieldWithPattern) {
                        iterator.remove();
                    }
                }
            }
    }

    @Nullable
    private static BannerPatternLayers getItemStackPatternListNbt(ItemStack stack) {
        if (stack.get(DataComponents.BANNER_PATTERNS) instanceof BannerPatternLayers bannerPatternsComponent) {
            return bannerPatternsComponent;
        }
        return null;
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void readNbtMixin(CompoundTag nbt, HolderLookup.Provider registryLookup, CallbackInfo info) {
        if (nbt.contains("PatternsComponent")) {
            BannerPatternLayers.CODEC.parse(registryLookup.createSerializationContext(NbtOps.INSTANCE), nbt.get("PatternsComponent")).result().ifPresent(patterns -> {
                setPattersComponent(patterns);
            });
        }
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    protected void writeNbt(CompoundTag nbt, HolderLookup.Provider registryLookup, CallbackInfo info) {
        if (getPatternsComponent() != null) {
            nbt.put("PatternsComponent", BannerPatternLayers.CODEC.encodeStart(registryLookup.createSerializationContext(NbtOps.INSTANCE), getPatternsComponent()).result().orElse(null));
        }
    }

    private void setPattersComponent(BannerPatternLayers bannerPatternsComponent) {
        this.bannerPatternsComponent = bannerPatternsComponent;
    }

    @Nullable
    private BannerPatternLayers getPatternsComponent() {
        return this.bannerPatternsComponent;
    }

}
