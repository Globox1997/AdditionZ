package net.additionz.mixin.accessor;

import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemFrame.class)
public interface ItemFrameEntityAccess {

    @Accessor("fixed")
    public boolean isFixed();

    @Accessor("fixed")
    public void setFixed(boolean fixed);
}
