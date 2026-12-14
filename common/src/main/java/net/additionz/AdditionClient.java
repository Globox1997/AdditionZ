package net.additionz;

import net.additionz.platform.Services;
import net.additionz.network.packet.ExperiencePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public class AdditionClient {

    public static final Identifier HUD_ID = AdditionMain.identifierOf("hud");

    private static final Identifier ORE_TEXTURE = AdditionMain.identifierOf("textures/gui/ore_icon.png");
    private static final Identifier TELEPORT_BARS_TEXTURE = AdditionMain.identifierOf("textures/gui/teleport_bars.png");

    private static int spyglassUsage = 0;

    public static void appendTooltip(ItemStack stack, List<Component> lines) {
        ItemStack lining = stack.get(AdditionMain.CHAINMAIL_LINING);
        if (lining != null && !lines.isEmpty()) {
            lines.add(1, Component.translatable("item.additionz.chainmail_lining", lining.getMaxDamage() - lining.getDamageValue(), lining.getMaxDamage()).withStyle(ChatFormatting.GRAY));
        }
    }

    public static void renderHud(GuiGraphicsExtractor context, DeltaTracker tickDelta) {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) {
            if (client.player.isUsingItem()) {
                if (AdditionMain.CONFIG.teleport_scroll && client.player.getUseItem().is(AdditionMain.TELEPORT_SCROLL)) {
                    int useTime = (int) (client.player.getTicksUsingItem() / 200f * 182.0f);

                    context.blit(RenderPipelines.GUI_TEXTURED, TELEPORT_BARS_TEXTURE, context.guiWidth() / 2 - 91, context.guiHeight() - 57, 0.0F, 0.0F, 182, 5, 256, 256);
                    if (useTime > 0) {
                        context.blit(RenderPipelines.GUI_TEXTURED, TELEPORT_BARS_TEXTURE, context.guiWidth() / 2 - 91, context.guiHeight() - 57, 0.0F, 5.0F, useTime, 5, 256, 256);
                    }
                } else if (!renderOreIcon(context, client) && spyglassUsage != 0) {
                    spyglassUsage = 0;
                }
            }
        }
    }

    private static boolean renderOreIcon(GuiGraphicsExtractor context, Minecraft client) {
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
                                context.blit(RenderPipelines.GUI_TEXTURED, ORE_TEXTURE, (client.getWindow().getGuiScaledWidth() / 2), (client.getWindow().getGuiScaledHeight() / 2) - 16, 0.0F, 0.0F, 16, 16,
                                        16, 16);
                                if (spyglassUsage == 0) {
                                    Services.network().sendToServer(new ExperiencePacket(1));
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
