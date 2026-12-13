package net.additionz.misc;

import com.mojang.blaze3d.vertex.PoseStack;

import net.additionz.util.VillagerModelUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.npc.VillagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.VillagerRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Pose;

@Environment(EnvType.CLIENT)
public class VillagerEntitySleepingFeatureRenderer extends RenderLayer<VillagerRenderState, VillagerModel> {

    private static final RenderType EYE_LAYER = RenderTypes.entityCutout(Identifier.fromNamespaceAndPath("additionz", "textures/entity/sleeping_villager_eyes.png"));

    public VillagerEntitySleepingFeatureRenderer(RenderLayerParent<VillagerRenderState, VillagerModel> featureRendererContext) {
        super(featureRendererContext);
    }

    @Override
    public void submit(PoseStack matrixStack, SubmitNodeCollector submitNodeCollector, int light, VillagerRenderState state, float yRot, float xRot) {
        if (state.hasPose(Pose.SLEEPING) && !state.isBaby && !VillagerModelUtil.hasCustomModel()) {
            submitNodeCollector.order(1).submitModel(this.getParentModel(), state, matrixStack, EYE_LAYER, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
        }
    }

}
