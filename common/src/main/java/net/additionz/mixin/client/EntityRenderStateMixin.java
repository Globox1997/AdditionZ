package net.additionz.mixin.client;

import net.additionz.access.RenderStateAccess;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public class EntityRenderStateMixin implements RenderStateAccess {

    @Unique
    private int additionzFlags = 0;

    @Override
    public boolean additionz$getFlag(int key) {
        return (this.additionzFlags & (1 << key)) != 0;
    }

    @Override
    public void additionz$setFlag(int key, boolean value) {
        if (value) {
            this.additionzFlags |= 1 << key;
        } else {
            this.additionzFlags &= ~(1 << key);
        }
    }

}
