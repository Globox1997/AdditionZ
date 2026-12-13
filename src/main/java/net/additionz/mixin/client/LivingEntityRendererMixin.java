package net.additionz.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.additionz.access.PassiveAgeAccess;
import net.additionz.util.RenderStateUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void extractRenderStateMixin(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo info) {
        RenderStateUtil.set(state, RenderStateUtil.IMMATURE, entity instanceof PassiveAgeAccess passiveAgeAccess && passiveAgeAccess.isImmature());
    }

    @Inject(method = "scale", at = @At("HEAD"))
    private void scaleMixin(LivingEntityRenderState state, PoseStack matrices, CallbackInfo info) {
        if (RenderStateUtil.is(state, RenderStateUtil.IMMATURE)) {
            matrices.scale(0.8F, 0.8F, 0.8F);
        }
        if (state instanceof VillagerRenderState && RenderStateUtil.is(state, RenderStateUtil.FEMALE_VILLAGER)) {
            matrices.scale(0.9f, 0.9f, 0.9f);
        }
    }

}
