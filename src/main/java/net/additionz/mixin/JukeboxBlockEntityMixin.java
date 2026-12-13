package net.additionz.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JukeboxBlockEntity.class)
public abstract class JukeboxBlockEntityMixin extends BlockEntity {

    @Shadow
    private ItemStack item;

    public JukeboxBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void readNbtMixin(CompoundTag nbt, HolderLookup.Provider registryLookup, CallbackInfo info) {
        if (nbt != null && nbt.contains("EmptyRecordItem") && nbt.getBoolean("EmptyRecordItem")) {
            this.item = ItemStack.EMPTY;
            this.setChanged();
        }
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    protected void writeNbtMixin(CompoundTag nbt, HolderLookup.Provider registryLookup, CallbackInfo info) {
        nbt.putBoolean("EmptyRecordItem", getTheItem().isEmpty());
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(Provider registryLookup) {
        return this.saveWithoutMetadata(registryLookup);
    }

    @Shadow
    public ItemStack getTheItem() {
        return null;
    }

}
