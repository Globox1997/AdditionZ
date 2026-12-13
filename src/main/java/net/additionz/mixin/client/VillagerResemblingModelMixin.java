package net.additionz.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.additionz.access.VillagerAccess;
import net.additionz.util.RenderStateUtil;
import net.additionz.util.VillagerModelUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;

@Environment(EnvType.CLIENT)
@Mixin(VillagerModel.class)
public abstract class VillagerResemblingModelMixin implements VillagerAccess {

    @Shadow
    @Final
    private ModelPart head;

    @Override
    public ModelPart getNose() {
        return this.head.getChild("nose");
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/VillagerRenderState;)V", at = @At("TAIL"))
    private void setupAnimMixin(VillagerRenderState state, CallbackInfo info) {
        if (!state.isBaby && !VillagerModelUtil.hasCustomModel() && RenderStateUtil.is(state, RenderStateUtil.FEMALE_VILLAGER)) {
            ModelPart nose = this.getNose();
            nose.y = -2.3f;
            nose.z = -1.2f;
            nose.xScale = 0.7f;
            nose.yScale = 0.7f;
            nose.zScale = 0.7f;
        }
    }

}
