package net.additionz.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.mojang.blaze3d.vertex.PoseStack;
import net.additionz.AdditionMain;
import net.additionz.access.VillagerAccess;
import net.additionz.misc.VillagerEntitySleepingFeatureRenderer;
import net.additionz.util.VillagerModelUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;

@Environment(EnvType.CLIENT)
@Mixin(VillagerRenderer.class)
public abstract class VillagerEntityRendererMixin extends MobRenderer<Villager, VillagerModel<Villager>> {

    @Unique
    private static final ResourceLocation FEMALE_TEXTURE = ResourceLocation.parse("textures/entity/villager/female_villager.png");
    @Unique
    private static final ResourceLocation FRESH_ANIMATIONS_FEMALE_TEXTURE = AdditionMain.identifierOf("textures/entity/villager/female_villager_fresh_animations.png");

    public VillagerEntityRendererMixin(Context context, VillagerModel<Villager> entityModel, float f) {
        super(context, entityModel, f);
    }

    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/VillagerRenderer;addLayer(Lnet/minecraft/client/renderer/entity/layers/RenderLayer;)Z"))
    private void initMixin(EntityRendererProvider.Context ctx, CallbackInfo info) {
        if (AdditionMain.CONFIG.villager_sleeping_eyes) {
            this.addLayer(new VillagerEntitySleepingFeatureRenderer((VillagerRenderer) (Object) this));
        }
    }

    @Inject(method = "getTextureLocation", at = @At("RETURN"), cancellable = true)
    private void getTextureMixin(Villager villagerEntity, CallbackInfoReturnable<ResourceLocation> info) {
        if (AdditionMain.CONFIG.villager_gender && !((VillagerAccess) villagerEntity).isMaleVillager()) {
            info.setReturnValue(VillagerModelUtil.hasFreshAnimationsModel() ? FRESH_ANIMATIONS_FEMALE_TEXTURE : FEMALE_TEXTURE);
        }
    }

    @Inject(method = "scale", at = @At("TAIL"))
    protected void scale(Villager villagerEntity, PoseStack matrixStack, float f, CallbackInfo info) {
        if (AdditionMain.CONFIG.villager_gender && !((VillagerAccess) villagerEntity).isMaleVillager()) {
            matrixStack.scale(0.9f, 0.9f, 0.9f);
        }
    }

    @Override
    public void render(Villager villagerEntity, float f, float g, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i) {
        if (VillagerModelUtil.hasCustomModel()) {
            super.render(villagerEntity, f, g, matrixStack, vertexConsumerProvider, i);
            return;
        }
        ModelPart nose = ((VillagerAccess) this.getModel()).getNose();
        if (AdditionMain.CONFIG.villager_gender && !((VillagerAccess) villagerEntity).isMaleVillager()) {
            nose.y = -2.3f;
            nose.z = -1.2f;
            nose.xScale = 0.7f;
            nose.yScale = 0.7f;
            nose.zScale = 0.7f;
        } else {
            nose.y = -2.0f;
            nose.z = 0.0f;
            nose.xScale = 1.0f;
            nose.yScale = 1.0f;
            nose.zScale = 1.0f;
        }
        super.render(villagerEntity, f, g, matrixStack, vertexConsumerProvider, i);
    }

}
