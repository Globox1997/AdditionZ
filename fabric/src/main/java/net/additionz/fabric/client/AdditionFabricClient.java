package net.additionz.fabric.client;

import net.additionz.AdditionClient;
import net.additionz.AdditionMain;
import net.additionz.block.JukeBoxEntityRenderer;
import net.additionz.block.render.ChunkLoaderRenderer;
import net.additionz.block.screen.ChunkLoaderScreen;
import net.additionz.misc.FletchingScreen;
import net.additionz.misc.VillagerEntitySleepingFeatureRenderer;
import net.additionz.network.AdditionClientPacket;
import net.additionz.network.packet.ElytraPacket;
import net.additionz.network.packet.EntityFlagPacket;
import net.additionz.network.packet.TotemPacket;
import net.additionz.util.StampedeClientUtil;
import net.additionz.util.VillagerModelUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

public class AdditionFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(TotemPacket.PACKET_ID, (payload, context) -> context.client().execute(AdditionClientPacket::handleTotem));
        ClientPlayNetworking.registerGlobalReceiver(ElytraPacket.PACKET_ID, (payload, context) -> context.client().execute(() -> AdditionClientPacket.handleElytra(payload)));
        ClientPlayNetworking.registerGlobalReceiver(EntityFlagPacket.PACKET_ID, (payload, context) -> context.client().execute(() -> AdditionClientPacket.handleEntityFlag(payload)));

        if (VillagerModelUtil.shouldRegisterReloadListener()) {
            ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(VillagerModelUtil.RELOAD_LISTENER_ID, VillagerModelUtil.RELOAD_LISTENER);
        }
        ClientTickEvents.END_LEVEL_TICK.register(StampedeClientUtil::onClientLevelTick);
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> AdditionClient.appendTooltip(stack, lines));

        MenuScreens.register(AdditionMain.FLETCHING, FletchingScreen::new);
        MenuScreens.register(AdditionMain.CHUNK_LOADER_SCREEN_HANDLER, ChunkLoaderScreen::new);
        BlockEntityRenderers.register(BlockEntityTypes.JUKEBOX, JukeBoxEntityRenderer::new);
        BlockEntityRenderers.register(AdditionMain.CHUNK_LOADER_ENTITY, ChunkLoaderRenderer::new);
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (AdditionMain.CONFIG.villager_sleeping_eyes && entityRenderer instanceof VillagerRenderer villagerRenderer) {
                registrationHelper.register(new VillagerEntitySleepingFeatureRenderer(villagerRenderer));
            }
        });
        HudElementRegistry.addLast(AdditionClient.HUD_ID, AdditionClient::renderHud);
    }

}
