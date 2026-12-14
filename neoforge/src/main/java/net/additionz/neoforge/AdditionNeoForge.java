package net.additionz.neoforge;

import net.additionz.AdditionMain;
import net.additionz.data.ExperienceLoader;
import net.additionz.data.TradeOfferLoader;
import net.additionz.neoforge.data.ConfigCondition;
import net.additionz.network.AdditionServerPacket;
import net.additionz.network.packet.*;
import net.additionz.util.ChainmailUtil;
import net.additionz.util.FletchingUtil;
import net.additionz.util.ItemFrameUtil;
import net.additionz.util.LadderUtil;
import net.additionz.util.ShovelUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.living.ArmorHurtEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(AdditionMain.MOD_ID)
public class AdditionNeoForge {

    public AdditionNeoForge(IEventBus modBus) {
        AdditionMain.init();

        modBus.addListener(RegisterEvent.class, AdditionNeoForge::register);
        modBus.addListener(RegisterPayloadHandlersEvent.class, AdditionNeoForge::registerPayloads);
        modBus.addListener(EntityAttributeModificationEvent.class, event -> event.add(EntityTypes.PLAYER, AdditionMain.GENERIC_RANGE_ATTACK_DAMAGE));

        NeoForge.EVENT_BUS.addListener(LootTableLoadEvent.class, event -> AdditionMain.modifyLootTable(event.getKey(), event.getTable()::addPool));
        NeoForge.EVENT_BUS.addListener(ArmorHurtEvent.class, event -> event.getArmorMap().forEach((slot, entry) -> {
            if (entry.originalDamage > 0.0F) {
                ChainmailUtil.damageArmorLining(event.getEntity(), entry.armorItemStack, (int) entry.originalDamage);
            }
        }));
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                AdditionServerPacket.onDisconnect(serverPlayer);
            }
        });
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.EntityInteract.class, event -> {
            InteractionResult result = ItemFrameUtil.useEntity(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget());
            if (result != InteractionResult.PASS) {
                event.setCanceled(true);
                event.setCancellationResult(result);
            }
        });
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickBlock.class, event -> {
            InteractionResult result = LadderUtil.useBlock(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
            if (result != InteractionResult.PASS) {
                event.setCanceled(true);
                event.setCancellationResult(result);
            }
        });
        NeoForge.EVENT_BUS.addListener(UseItemOnBlockEvent.class, event -> {
            InteractionResult result = null;
            if (event.getUsePhase() == UseItemOnBlockEvent.UsePhase.BLOCK && event.getPlayer() != null) {
                result = FletchingUtil.useWithoutItem(event.getLevel().getBlockState(event.getPos()), event.getLevel(), event.getPos(), event.getPlayer());
            } else if (event.getUsePhase() == UseItemOnBlockEvent.UsePhase.ITEM_AFTER_BLOCK) {
                result = ShovelUtil.useOn(event.getUseOnContext());
            }
            if (result != null) {
                event.cancelWithResult(result);
            }
        });
        NeoForge.EVENT_BUS.addListener(AddServerReloadListenersEvent.class, event -> {
            event.addListener(AdditionMain.identifierOf("experience_loader"), new ExperienceLoader());
            event.addListener(AdditionMain.identifierOf("trade_offer_loader"), new TradeOfferLoader());
        });
    }

    private static void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.CONDITION_CODECS, helper -> helper.register(AdditionMain.identifierOf("config"), ConfigCondition.CODEC));
        event.register(Registries.DATA_COMPONENT_TYPE, helper -> AdditionMain.registerDataComponents(helper::register));
        event.register(Registries.SOUND_EVENT, helper -> AdditionMain.registerSoundEvents(helper::register));
        event.register(Registries.ATTRIBUTE, helper -> AdditionMain.registerAttributes(helper::register));
        event.register(Registries.BLOCK, helper -> AdditionMain.registerBlocks(helper::register));
        event.register(Registries.ITEM, helper -> AdditionMain.registerItems(helper::register));
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> AdditionMain.registerBlockEntities(helper::register));
        event.register(Registries.MENU, helper -> AdditionMain.registerMenus(helper::register));
        event.register(Registries.RECIPE_TYPE, helper -> AdditionMain.registerRecipeTypes(helper::register));
        event.register(Registries.RECIPE_SERIALIZER, helper -> AdditionMain.registerRecipeSerializers(helper::register));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> AdditionMain.registerCreativeTabs(helper::register,
                CreativeModeTab.builder().displayItems((parameters, output) -> AdditionMain.addCreativeTabItems(output::accept))));
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToServer(StampedePacket.PACKET_ID, StampedePacket.PACKET_CODEC, (payload, context) -> AdditionServerPacket.handleStampede((ServerPlayer) context.player(), payload));
        registrar.playToServer(ExperiencePacket.PACKET_ID, ExperiencePacket.PACKET_CODEC, (payload, context) -> AdditionServerPacket.handleExperience((ServerPlayer) context.player(), payload));
        registrar.playToServer(ChunkLoaderPacket.PACKET_ID, ChunkLoaderPacket.PACKET_CODEC, (payload, context) -> AdditionServerPacket.handleChunkLoader((ServerPlayer) context.player(), payload));
        registrar.playToServer(EmptyToChestsPacket.PACKET_ID, EmptyToChestsPacket.PACKET_CODEC,
                (payload, context) -> AdditionServerPacket.handleEmptyToChests((ServerPlayer) context.player(), payload));

        registrar.playToClient(TotemPacket.PACKET_ID, TotemPacket.PACKET_CODEC);
        registrar.playToClient(ElytraPacket.PACKET_ID, ElytraPacket.PACKET_CODEC);
        registrar.playToClient(EntityFlagPacket.PACKET_ID, EntityFlagPacket.PACKET_CODEC);
    }

}
