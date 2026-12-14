package net.additionz.fabric;

import net.additionz.AdditionMain;
import net.additionz.data.ConfigResourceCondition;
import net.additionz.data.ExperienceLoader;
import net.additionz.data.TradeOfferLoader;
import net.additionz.network.AdditionServerPacket;
import net.additionz.network.packet.*;
import net.additionz.util.FletchingUtil;
import net.additionz.util.ItemFrameUtil;
import net.additionz.util.LadderUtil;
import net.additionz.util.ShovelUtil;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.event.player.BlockEvents;
import net.fabricmc.fabric.api.event.player.ItemEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.EntityTypes;

public class AdditionFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        AdditionMain.init();
        ResourceConditions.register(ConfigResourceCondition.TYPE);

        AdditionMain.registerDataComponents((id, value) -> Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, value));
        AdditionMain.registerSoundEvents((id, value) -> Registry.register(BuiltInRegistries.SOUND_EVENT, id, value));
        AdditionMain.registerAttributes((id, value) -> Registry.register(BuiltInRegistries.ATTRIBUTE, id, value));
        AdditionMain.registerBlocks((id, value) -> Registry.register(BuiltInRegistries.BLOCK, id, value));
        AdditionMain.registerItems((id, value) -> Registry.register(BuiltInRegistries.ITEM, id, value));
        AdditionMain.registerBlockEntities((id, value) -> Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, value));
        AdditionMain.registerMenus((id, value) -> Registry.register(BuiltInRegistries.MENU, id, value));
        AdditionMain.registerRecipeTypes((id, value) -> Registry.register(BuiltInRegistries.RECIPE_TYPE, id, value));
        AdditionMain.registerRecipeSerializers((id, value) -> Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id, value));
        AdditionMain.registerCreativeTabs((id, value) -> Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, value),
                FabricCreativeModeTab.builder().displayItems((parameters, output) -> AdditionMain.addCreativeTabItems(output::accept)));

        FabricDefaultAttributeRegistry.MODIFY.register(context -> context.modify(EntityTypes.PLAYER, (type, builder) -> builder.add(AdditionMain.GENERIC_RANGE_ATTACK_DAMAGE)));

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> AdditionMain.modifyLootTable(key, tableBuilder::pool));

        PayloadTypeRegistry.serverboundPlay().register(StampedePacket.PACKET_ID, StampedePacket.PACKET_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ExperiencePacket.PACKET_ID, ExperiencePacket.PACKET_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ChunkLoaderPacket.PACKET_ID, ChunkLoaderPacket.PACKET_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(EmptyToChestsPacket.PACKET_ID, EmptyToChestsPacket.PACKET_CODEC);

        PayloadTypeRegistry.clientboundPlay().register(TotemPacket.PACKET_ID, TotemPacket.PACKET_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ElytraPacket.PACKET_ID, ElytraPacket.PACKET_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ChunkLoaderBlockPacket.PACKET_ID, ChunkLoaderBlockPacket.PACKET_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EntityFlagPacket.PACKET_ID, EntityFlagPacket.PACKET_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(StampedePacket.PACKET_ID, (payload, context) -> context.server().execute(() -> AdditionServerPacket.handleStampede(context.player(), payload)));
        ServerPlayNetworking.registerGlobalReceiver(ExperiencePacket.PACKET_ID, (payload, context) -> context.server().execute(() -> AdditionServerPacket.handleExperience(context.player(), payload)));
        ServerPlayNetworking.registerGlobalReceiver(ChunkLoaderPacket.PACKET_ID, (payload, context) -> context.server().execute(() -> AdditionServerPacket.handleChunkLoader(context.player(), payload)));
        ServerPlayNetworking.registerGlobalReceiver(EmptyToChestsPacket.PACKET_ID,
                (payload, context) -> context.server().execute(() -> AdditionServerPacket.handleEmptyToChests(context.player(), payload)));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> AdditionServerPacket.onDisconnect(handler.getPlayer()));

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> ItemFrameUtil.useEntity(player, world, hand, entity));
        ItemEvents.USE_ON.register(ShovelUtil::useOn);
        BlockEvents.USE_WITHOUT_ITEM.register((state, world, pos, player, hit) -> FletchingUtil.useWithoutItem(state, world, pos, player));
        UseBlockCallback.EVENT.register(LadderUtil::useBlock);

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(AdditionMain.identifierOf("experience_loader"), new ExperienceLoader());
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(AdditionMain.identifierOf("trade_offer_loader"), new TradeOfferLoader());
    }

}
