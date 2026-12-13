package net.additionz.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.additionz.AdditionMain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class JukeBoxEntityRenderer implements BlockEntityRenderer<JukeboxBlockEntity, JukeBoxEntityRenderer.JukeboxRenderState> {

    private final boolean isAmendmentsLoaded = FabricLoader.getInstance().isModLoaded("amendments");
    private final ItemModelResolver itemModelResolver;

    public JukeBoxEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemModelResolver = ctx.itemModelResolver();
    }

    @Override
    public JukeboxRenderState createRenderState() {
        return new JukeboxRenderState();
    }

    @Override
    public void extractRenderState(JukeboxBlockEntity blockEntity, JukeboxRenderState state, float tickDelta, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, tickDelta, cameraPosition, breakProgress);
        ItemStack disc = blockEntity.getTheItem();
        if (!this.isAmendmentsLoaded && AdditionMain.CONFIG.show_jukebox_disc && disc != null && !disc.isEmpty()) {
            this.itemModelResolver.updateForTopItem(state.disc, disc, ItemDisplayContext.GROUND, blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong());
            state.discLight = blockEntity.getLevel() != null ? LightCoordsUtil.getLightCoords(blockEntity.getLevel(), blockEntity.getBlockPos().above()) : state.lightCoords;
        } else {
            state.disc.clear();
        }
    }

    @Override
    public void submit(JukeboxRenderState state, PoseStack matrices, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (!state.disc.isEmpty()) {
            matrices.pushPose();
            matrices.translate(0.5D, 0.85D, 0.5D);
            matrices.scale(1.2f, 1.2f, 1.2f);
            matrices.rotateDegrees(Axis.YP, 90.0f);
            state.disc.submit(matrices, submitNodeCollector, state.discLight, OverlayTexture.NO_OVERLAY, 0);
            matrices.popPose();
        }
    }

    public static class JukeboxRenderState extends BlockEntityRenderState {
        public final ItemStackRenderState disc = new ItemStackRenderState();
        public int discLight;
    }
}
