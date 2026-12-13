package net.additionz.misc;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.additionz.util.VillagerModelUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;

@Environment(EnvType.CLIENT)
public class VillagerEntitySleepingFeatureRenderer extends RenderLayer<Villager, VillagerModel<Villager>> {

    private static final RenderType EYE_LAYER = RenderType.entityCutoutNoCull(ResourceLocation.fromNamespaceAndPath("additionz", "textures/entity/sleeping_villager_eyes.png"));

    public VillagerEntitySleepingFeatureRenderer(RenderLayerParent<Villager, VillagerModel<Villager>> featureRendererContext) {
        super(featureRendererContext);
    }

    @Override
    public void render(PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int i, Villager villagerEntity, float f, float g, float h, float j, float k, float l) {
        if (villagerEntity.isSleeping() && !VillagerModelUtil.hasCustomModel()) {
            VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(EYE_LAYER);
            RenderSystem.enableBlend();
            this.getParentModel().renderToBuffer(matrixStack, vertexConsumer, i, OverlayTexture.NO_OVERLAY, 15728640);
            RenderSystem.disableBlend();
        }
    }

}