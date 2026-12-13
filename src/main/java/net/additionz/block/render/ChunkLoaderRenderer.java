package net.additionz.block.render;

import com.mojang.blaze3d.vertex.PoseStack;

import net.additionz.block.entity.ChunkLoaderEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class ChunkLoaderRenderer implements BlockEntityRenderer<ChunkLoaderEntity, ChunkLoaderRenderer.ChunkLoaderRenderState> {

    private final ItemModelResolver itemModelResolver;

    public ChunkLoaderRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemModelResolver = ctx.itemModelResolver();
    }

    @Override
    public ChunkLoaderRenderState createRenderState() {
        return new ChunkLoaderRenderState();
    }

    @Override
    public void extractRenderState(ChunkLoaderEntity entity, ChunkLoaderRenderState state, float tickDelta, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(entity, state, tickDelta, cameraPosition, breakProgress);
        if (!entity.isUpgradeEmpty() && entity.getLevel() != null) {
            this.itemModelResolver.updateForTopItem(state.upgrade, entity.getUpgradeStack(), ItemDisplayContext.FIXED, entity.getLevel(), null, (int) entity.getBlockPos().asLong());
            state.gameTime = entity.getLevel().getGameTime();
        } else {
            state.upgrade.clear();
        }
    }

    @Override
    public void submit(ChunkLoaderRenderState state, PoseStack matrices, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (!state.upgrade.isEmpty()) {
            float h = Mth.cos((float) state.gameTime * 0.01f) * 360f;
            float k = Mth.sin(state.gameTime * 0.1f) / 2.0f + 0.5f;
            k = k * k + k;
            matrices.pushPose();
            matrices.translate(0.5f, 0.4f + k * 0.1f, 0.5f);
            matrices.scale(0.8f, 0.8f, 0.8f);
            Vector3f vector3f = new Vector3f(0.5f, 1.0f, 0.5f).normalize();
            matrices.rotate(new Quaternionf().rotationAxis(h * ((float) Math.PI / 180), vector3f));
            state.upgrade.submit(matrices, submitNodeCollector, 14680064, OverlayTexture.NO_OVERLAY, 0);
            matrices.popPose();
        }
    }

    public static class ChunkLoaderRenderState extends BlockEntityRenderState {
        public final ItemStackRenderState upgrade = new ItemStackRenderState();
        public long gameTime;
    }
}
