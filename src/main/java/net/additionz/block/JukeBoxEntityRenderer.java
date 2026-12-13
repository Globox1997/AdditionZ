package net.additionz.block;

import net.fabricmc.api.Environment;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.additionz.AdditionMain;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;

@Environment(EnvType.CLIENT)
public class JukeBoxEntityRenderer implements BlockEntityRenderer<JukeboxBlockEntity> {

    private final boolean isAmendmentsLoaded = FabricLoader.getInstance().isModLoaded("amendments");

    public JukeBoxEntityRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(JukeboxBlockEntity blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
        if (!isAmendmentsLoaded && blockEntity.getItem(0) != null && !blockEntity.getItem(0).isEmpty() && AdditionMain.CONFIG.show_jukebox_disc) {
            matrices.pushPose();
            matrices.translate(0.5D, 0.85D, 0.5D);
            matrices.scale(1.2f, 1.2f, 1.2f);
            matrices.mulPose(Axis.YP.rotationDegrees(90.0f));
            Minecraft.getInstance().getItemRenderer().renderStatic(blockEntity.getItem(0), ItemDisplayContext.GROUND,
                    LevelRenderer.getLightColor(blockEntity.getLevel(), blockEntity.getBlockPos().above()), overlay, matrices, vertexConsumers, blockEntity.getLevel(),
                    (int) blockEntity.getBlockPos().asLong());
            matrices.popPose();
        }
    }
}
