package net.additionz.block.render;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.PoseStack;
import net.additionz.block.entity.ChunkLoaderEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

@Environment(EnvType.CLIENT)
public class ChunkLoaderRenderer implements BlockEntityRenderer<ChunkLoaderEntity> {

    public ChunkLoaderRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(ChunkLoaderEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumerProvider, int light, int overlay) {
        if (entity != null && !entity.isUpgradeEmpty()) {
            float h = Mth.cos((float) entity.getLevel().getGameTime() * 0.01f) * 360f;
            float k = Mth.sin(entity.getLevel().getGameTime() * 0.1f) / 2.0f + 0.5f;
            k = k * k + k;
            matrices.pushPose();
            matrices.translate(0.5f, 0.4f + k * 0.1f, 0.5f);
            matrices.scale(0.8f, 0.8f, 0.8f);
            Vector3f vector3f = new Vector3f(0.5f, 1.0f, 0.5f).normalize();
            matrices.mulPose(new Quaternionf().rotationAxis(h * ((float) Math.PI / 180), vector3f));

            Minecraft.getInstance().getItemRenderer().renderStatic(entity.getUpgradeStack(), ItemDisplayContext.FIXED, 14680064, overlay, matrices, vertexConsumerProvider, entity.getLevel(),
                    (int) entity.getBlockPos().asLong());
            matrices.popPose();
        }
    }
}
