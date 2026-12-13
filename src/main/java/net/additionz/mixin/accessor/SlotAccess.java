package net.additionz.mixin.accessor;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Slot.class)
public interface SlotAccess {

    @Accessor("x")
    public void setX(int x);

    @Accessor("y")
    public void setY(int y);

}
