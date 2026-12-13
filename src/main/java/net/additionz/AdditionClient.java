package net.additionz;

import com.mojang.blaze3d.systems.RenderSystem;
import net.additionz.block.JukeBoxEntityRenderer;
import net.additionz.block.render.ChunkLoaderRenderer;
import net.additionz.block.screen.ChunkLoaderScreen;
import net.additionz.misc.FletchingScreen;
import net.additionz.network.AdditionClientPacket;
import net.additionz.network.packet.ExperiencePacket;
import net.additionz.util.VillagerModelUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

@Environment(EnvType.CLIENT)
public class AdditionClient implements ClientModInitializer {

    private static final ResourceLocation ORE_TEXTURE = AdditionMain.identifierOf("textures/gui/ore_icon.png");
    private static final ResourceLocation TELEPORT_BARS_TEXTURE = AdditionMain.identifierOf("textures/gui/teleport_bars.png");

    private static int spyglassUsage = 0;

    @Override
    public void onInitializeClient() {
        AdditionClientPacket.init();
        VillagerModelUtil.init();
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            ItemStack lining = stack.get(AdditionMain.CHAINMAIL_LINING);
            if (lining != null && !lines.isEmpty()) {
                lines.add(1, Component.translatable("item.additionz.chainmail_lining", lining.getMaxDamage() - lining.getDamageValue(), lining.getMaxDamage()).withStyle(ChatFormatting.GRAY));
            }
        });
        MenuScreens.register(AdditionMain.FLETCHING, FletchingScreen::new);
        MenuScreens.register(AdditionMain.CHUNK_LOADER_SCREEN_HANDLER, ChunkLoaderScreen::new);
        BlockEntityRenderers.register(BlockEntityType.JUKEBOX, JukeBoxEntityRenderer::new);
        BlockRenderLayerMap.INSTANCE.putBlock(AdditionMain.CHUNK_LOADER, RenderType.cutout());
        BlockEntityRenderers.register(AdditionMain.CHUNK_LOADER_ENTITY, ChunkLoaderRenderer::new);

        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.player != null) {
                if (client.player.isUsingItem()) {
                    if (AdditionMain.CONFIG.teleport_scroll && client.player.getUseItem().is(AdditionMain.TELEPORT_SCROLL)) {
                        int useTime = (int) (client.player.getTicksUsingItem() / 200f * 182.0f);

                        context.pose().pushPose();
                        context.pose().translate(0.0f, 0.0f, 51.0f);
                        context.blit(TELEPORT_BARS_TEXTURE, context.guiWidth() / 2 - 91, context.guiHeight() - 57, 0, 0, 182, 5);
                        if (useTime > 0) {
                            context.blit(TELEPORT_BARS_TEXTURE, context.guiWidth() / 2 - 91, context.guiHeight() - 57, 0, 5, useTime, 5);
                        }
                        context.pose().popPose();
                    } else if (!renderOreIcon(context, client) && spyglassUsage != 0) {
                        spyglassUsage = 0;
                    }
                }
            }
        });
    }

    private static boolean renderOreIcon(GuiGraphics context, Minecraft client) {
        if (AdditionMain.CONFIG.eagle_eyed_enchantment && client.player.isScoping() && (client.player.experienceLevel > 0 || client.player.isCreative())
                && client.player.getUseItem().isEnchanted()
                && client.player.getUseItem().getEnchantments().keySet().stream().anyMatch(entry -> entry.is(AdditionMain.EAGLE_EYED))) {
            HitResult hit = client.player.pick(128, 0, false);
            BlockPos pos = ((BlockHitResult) hit).getBlockPos();
            if (hit.getType() == HitResult.Type.BLOCK) {
                for (int k = -1; k < 2; k++) {
                    for (int i = -1; i < 2; i++) {
                        for (int u = -1; u < 2; u++) {
                            BlockPos otherPos = pos.above(k).north(i).east(u);
                            if (client.level.getBlockState(otherPos).is(AdditionMain.EAGLE_EYED_ORES)) {
                                context.pose().pushPose();
                                context.pose().translate(0.0f, 0.0f, 51.0f);
                                RenderSystem.enableBlend();
                                RenderSystem.defaultBlendFunc();
                                context.blit(ORE_TEXTURE, (client.getWindow().getGuiScaledWidth() / 2), (client.getWindow().getGuiScaledHeight() / 2) - 16, 0.0F, 0.0F, 16, 16, 16, 16);
                                context.pose().popPose();
                                if (spyglassUsage == 0) {
                                    ClientPlayNetworking.send(new ExperiencePacket(1));
                                }
                                spyglassUsage++;
                                return true;
                            }

                        }
                    }
                }
            }
        }
        return false;

    }

}
