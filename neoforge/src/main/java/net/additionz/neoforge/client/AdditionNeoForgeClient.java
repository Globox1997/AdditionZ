package net.additionz.neoforge.client;

import me.shedaniel.autoconfig.AutoConfigClient;
import net.additionz.AdditionClient;
import net.additionz.AdditionMain;
import net.additionz.block.JukeBoxEntityRenderer;
import net.additionz.block.render.ChunkLoaderRenderer;
import net.additionz.block.screen.ChunkLoaderScreen;
import net.additionz.config.AdditionConfig;
import net.additionz.misc.FletchingScreen;
import net.additionz.misc.VillagerEntitySleepingFeatureRenderer;
import net.additionz.network.AdditionClientPacket;
import net.additionz.network.packet.ElytraPacket;
import net.additionz.network.packet.EntityFlagPacket;
import net.additionz.network.packet.TotemPacket;
import net.additionz.util.StampedeClientUtil;
import net.additionz.util.VillagerModelUtil;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

@Mod(value = AdditionMain.MOD_ID, dist = Dist.CLIENT)
public class AdditionNeoForgeClient {

    public AdditionNeoForgeClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(RegisterClientPayloadHandlersEvent.class, event -> {
            event.register(TotemPacket.PACKET_ID, (payload, context) -> AdditionClientPacket.handleTotem());
            event.register(ElytraPacket.PACKET_ID, (payload, context) -> AdditionClientPacket.handleElytra(payload));
            event.register(EntityFlagPacket.PACKET_ID, (payload, context) -> AdditionClientPacket.handleEntityFlag(payload));
        });
        modBus.addListener(AddClientReloadListenersEvent.class, event -> {
            if (VillagerModelUtil.shouldRegisterReloadListener()) {
                event.addListener(VillagerModelUtil.RELOAD_LISTENER_ID, VillagerModelUtil.RELOAD_LISTENER);
            }
        });
        modBus.addListener(RegisterMenuScreensEvent.class, event -> {
            event.register(AdditionMain.FLETCHING, FletchingScreen::new);
            event.register(AdditionMain.CHUNK_LOADER_SCREEN_HANDLER, ChunkLoaderScreen::new);
        });
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
            event.registerBlockEntityRenderer(BlockEntityTypes.JUKEBOX, JukeBoxEntityRenderer::new);
            event.registerBlockEntityRenderer(AdditionMain.CHUNK_LOADER_ENTITY, ChunkLoaderRenderer::new);
        });
        modBus.addListener(EntityRenderersEvent.AddLayers.class, event -> {
            EntityRenderer<?, ?> renderer = event.getRenderer(EntityTypes.VILLAGER);
            if (AdditionMain.CONFIG.villager_sleeping_eyes && renderer instanceof VillagerRenderer villagerRenderer) {
                villagerRenderer.addLayer(new VillagerEntitySleepingFeatureRenderer(villagerRenderer));
            }
        });
        modBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerAboveAll(AdditionClient.HUD_ID, AdditionClient::renderHud));

        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel().isClientSide()) {
                StampedeClientUtil.onClientLevelTick(event.getLevel());
            }
        });
        NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class, event -> AdditionClient.appendTooltip(event.getItemStack(), event.getToolTip()));

        container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, parent) -> AutoConfigClient.getConfigScreen(AdditionConfig.class, parent).get());
    }

}
