package net.additionz.mixin.client;

import java.time.LocalDate;
import java.time.temporal.ChronoField;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import net.additionz.AdditionMain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
@Mixin(LevelRenderer.class)
public class WorldRendererMixin {

    private static final ResourceLocation POLAR_STAR = ResourceLocation.fromNamespaceAndPath("additionz", "textures/environment/star.png");
    private static final ResourceLocation BLUE_STAR = ResourceLocation.fromNamespaceAndPath("additionz", "textures/environment/blue_star.png");
    private static final ResourceLocation RED_STAR = ResourceLocation.fromNamespaceAndPath("additionz", "textures/environment/red_star.png");
    private static final ResourceLocation GREEN_STAR = ResourceLocation.fromNamespaceAndPath("additionz", "textures/environment/green_star.png");

    @Shadow
    @Mutable
    @Final
    private Minecraft minecraft;

    @Inject(method = "renderSky(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;FLnet/minecraft/client/Camera;ZLjava/lang/Runnable;)V", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(ILnet/minecraft/resources/ResourceLocation;)V", ordinal = 0), locals = LocalCapture.CAPTURE_FAILSOFT)
    private void renderSkyMixin(Matrix4f matrix4f, Matrix4f projectionMatrix, float tickDelta, Camera camera, boolean thickFog, Runnable fogCallback, CallbackInfo info,
            FogType cameraSubmersionType, PoseStack matrices, Vec3 vec3d, float f, float g, float h, Tesselator tessellator) {

        BufferBuilder bufferBuilder = null;
        if (AdditionMain.CONFIG.polar_star) {
            matrices.pushPose();
            matrices.mulPose(Axis.YP.rotationDegrees(25.0f));
            matrices.mulPose(Axis.ZP.rotationDegrees(90.0f));
            Matrix4f matrix4fStar = matrices.last().pose();
            RenderSystem.setShaderTexture(0, POLAR_STAR);
            bufferBuilder = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            int k = 1; // size
            bufferBuilder.addVertex(matrix4fStar, -k, 100.0f, -k).setUv(0.0f, 0.0f);
            bufferBuilder.addVertex(matrix4fStar, k, 100.0f, -k).setUv(1.0f, 0.0f);
            bufferBuilder.addVertex(matrix4fStar, k, 100.0f, k).setUv(1.0f, 1.0f);
            bufferBuilder.addVertex(matrix4fStar, -k, 100.0f, k).setUv(0.0f, 1.0f);
            BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());
            matrices.popPose();
        }

        if (AdditionMain.CONFIG.other_stars && this.minecraft.player != null && this.minecraft.player.isScoping()) {
            matrices.pushPose();
            LocalDate localDate = LocalDate.now();
            int i = localDate.get(ChronoField.DAY_OF_MONTH);
            int j = localDate.get(ChronoField.MONTH_OF_YEAR);

            matrices.mulPose(Axis.YP.rotationDegrees(i * j));
            matrices.mulPose(Axis.ZP.rotationDegrees(i * j));
            Matrix4f matrix4fStar = matrices.last().pose();
            RenderSystem.setShaderTexture(0, BLUE_STAR);
            bufferBuilder = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            int k = 1; // size
            bufferBuilder.addVertex(matrix4fStar, -k, 100.0f, -k).setUv(0.0f, 0.0f);
            bufferBuilder.addVertex(matrix4fStar, k, 100.0f, -k).setUv(1.0f, 0.0f);
            bufferBuilder.addVertex(matrix4fStar, k, 100.0f, k).setUv(1.0f, 1.0f);
            bufferBuilder.addVertex(matrix4fStar, -k, 100.0f, k).setUv(0.0f, 1.0f);
            BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());

            matrices.mulPose(Axis.YP.rotationDegrees(i * j));
            matrices.mulPose(Axis.ZP.rotationDegrees(i * j + 90.0f));
            matrix4fStar = matrices.last().pose();
            RenderSystem.setShaderTexture(0, RED_STAR);
            bufferBuilder = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

            k = 2; // size
            bufferBuilder.addVertex(matrix4fStar, -k, 100.0f, -k).setUv(0.0f, 0.0f);
            bufferBuilder.addVertex(matrix4fStar, k, 100.0f, -k).setUv(1.0f, 0.0f);
            bufferBuilder.addVertex(matrix4fStar, k, 100.0f, k).setUv(1.0f, 1.0f);
            bufferBuilder.addVertex(matrix4fStar, -k, 100.0f, k).setUv(0.0f, 1.0f);
            BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());

            matrices.mulPose(Axis.YP.rotationDegrees(i * j + 45.0f));
            matrices.mulPose(Axis.ZP.rotationDegrees(i * j + 180.0f));
            matrix4fStar = matrices.last().pose();
            RenderSystem.setShaderTexture(0, GREEN_STAR);
            bufferBuilder = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            k = 1; // size
            bufferBuilder.addVertex(matrix4fStar, -k, 100.0f, -k).setUv(0.0f, 0.0f);
            bufferBuilder.addVertex(matrix4fStar, k, 100.0f, -k).setUv(1.0f, 0.0f);
            bufferBuilder.addVertex(matrix4fStar, k, 100.0f, k).setUv(1.0f, 1.0f);
            bufferBuilder.addVertex(matrix4fStar, -k, 100.0f, k).setUv(0.0f, 1.0f);
            BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());
            matrices.popPose();
        }
    }
}
