package net.additionz.mixin.client;

import java.time.LocalDate;
import java.time.temporal.ChronoField;

import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.vertex.VertexFormat;

import net.additionz.AdditionMain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

@Environment(EnvType.CLIENT)
@Mixin(SkyRenderer.class)
public class WorldRendererMixin {

    @Unique
    private static final Identifier POLAR_STAR = Identifier.fromNamespaceAndPath("additionz", "textures/environment/star.png");
    @Unique
    private static final Identifier BLUE_STAR = Identifier.fromNamespaceAndPath("additionz", "textures/environment/blue_star.png");
    @Unique
    private static final Identifier RED_STAR = Identifier.fromNamespaceAndPath("additionz", "textures/environment/red_star.png");
    @Unique
    private static final Identifier GREEN_STAR = Identifier.fromNamespaceAndPath("additionz", "textures/environment/green_star.png");

    @Unique
    private static GpuBuffer starQuadBuffer;

    @Shadow
    @Final
    private RenderSystem.AutoStorageIndexBuffer quadIndices;

    @Inject(method = "render", at = @At("HEAD"))
    private void renderMixin(GpuBufferSlice skyFog, SkyRenderState state, CallbackInfo info) {
        if (AdditionMain.CONFIG.polar_star || AdditionMain.CONFIG.other_stars) {
            TextureManager textureManager = Minecraft.getInstance().getTextureManager();
            textureManager.getTexture(POLAR_STAR);
            textureManager.getTexture(BLUE_STAR);
            textureManager.getTexture(RED_STAR);
            textureManager.getTexture(GREEN_STAR);
            getStarQuadBuffer();
        }
    }

    @Inject(method = "renderSun", at = @At("HEAD"))
    private void renderSunMixin(RenderPass renderPass, float rainBrightness, PoseStack matrices, CallbackInfo info) {
        if (AdditionMain.CONFIG.polar_star) {
            matrices.pushPose();
            matrices.rotateDegrees(Axis.YP, 25.0f);
            matrices.rotateDegrees(Axis.ZP, 90.0f);
            this.drawStar(renderPass, matrices, POLAR_STAR, 1.0f, rainBrightness);
            matrices.popPose();
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (AdditionMain.CONFIG.other_stars && minecraft.player != null && minecraft.player.isScoping()) {
            matrices.pushPose();
            LocalDate localDate = LocalDate.now();
            int i = localDate.get(ChronoField.DAY_OF_MONTH);
            int j = localDate.get(ChronoField.MONTH_OF_YEAR);

            matrices.rotateDegrees(Axis.YP, i * j);
            matrices.rotateDegrees(Axis.ZP, i * j);
            this.drawStar(renderPass, matrices, BLUE_STAR, 1.0f, rainBrightness);

            matrices.rotateDegrees(Axis.YP, i * j);
            matrices.rotateDegrees(Axis.ZP, i * j + 90.0f);
            this.drawStar(renderPass, matrices, RED_STAR, 2.0f, rainBrightness);

            matrices.rotateDegrees(Axis.YP, i * j + 45.0f);
            matrices.rotateDegrees(Axis.ZP, i * j + 180.0f);
            this.drawStar(renderPass, matrices, GREEN_STAR, 1.0f, rainBrightness);
            matrices.popPose();
        }
    }

    @Unique
    private void drawStar(RenderPass renderPass, PoseStack matrices, Identifier texture, float size, float rainBrightness) {
        Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
        modelViewStack.pushMatrix();
        modelViewStack.mul(matrices.last().pose());
        modelViewStack.translate(0.0F, 100.0F, 0.0F);
        modelViewStack.scale(size, 1.0F, size);
        Matrix4f modelViewMatrix = new Matrix4f(modelViewStack);
        modelViewStack.popMatrix();
        GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(modelViewMatrix, new Vector4f(1.0F, 1.0F, 1.0F, rainBrightness));
        AbstractTexture starTexture = Minecraft.getInstance().getTextureManager().getTexture(texture);

        renderPass.pushDebugGroup(() -> "AdditionZ star");
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.CELESTIAL));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", dynamicTransforms);
        renderPass.setUniform("Sampler0", starTexture.getTextureView(), starTexture.getSampler());
        renderPass.setVertexBuffer(0, getStarQuadBuffer().slice());
        renderPass.setIndexBuffer(this.quadIndices.getBuffer(6), this.quadIndices.type());
        renderPass.drawIndexed(6, 1, 0, 0, 0);
        renderPass.popDebugGroup();
    }

    @Unique
    private static GpuBuffer getStarQuadBuffer() {
        if (starQuadBuffer == null) {
            VertexFormat format = DefaultVertexFormat.POSITION_TEX;
            try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(4 * format.getVertexSize())) {
                BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, format);
                bufferBuilder.addVertex(-1.0F, 0.0F, -1.0F).setUv(0.0F, 0.0F);
                bufferBuilder.addVertex(1.0F, 0.0F, -1.0F).setUv(1.0F, 0.0F);
                bufferBuilder.addVertex(1.0F, 0.0F, 1.0F).setUv(1.0F, 1.0F);
                bufferBuilder.addVertex(-1.0F, 0.0F, 1.0F).setUv(0.0F, 1.0F);
                try (MeshData mesh = bufferBuilder.buildOrThrow()) {
                    starQuadBuffer = RenderSystem.getDevice().createBuffer(() -> "AdditionZ star quad", 32, mesh.vertexBuffer());
                }
            }
        }
        return starQuadBuffer;
    }
}
