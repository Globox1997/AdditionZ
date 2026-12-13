package net.additionz.mixin.accessor;

import net.minecraft.entity.decoration.ItemFrameEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemFrameEntity.class)
public interface ItemFrameEntityAccess {

    @Accessor("fixed")
    public boolean isFixed();

    @Accessor("fixed")
    public void setFixed(boolean fixed);
}
