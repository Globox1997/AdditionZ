package net.additionz;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.additionz.block.ChunkLoaderBlock;
import net.additionz.block.entity.ChunkLoaderEntity;
import net.additionz.block.screen.ChunkLoaderScreenHandler;
import net.additionz.config.AdditionConfig;
import net.additionz.data.ExperienceLoader;
import net.additionz.data.TradeOfferLoader;
import net.additionz.item.TeleportPotion;
import net.additionz.item.TeleportScrollItem;
import net.additionz.misc.ChainmailLiningRecipe;
import net.additionz.misc.FletchingRecipe;
import net.additionz.misc.FletchingScreenHandler;
import net.additionz.network.AdditionServerPacket;
import net.additionz.util.ItemFrameUtil;
import net.additionz.util.LadderUtil;
import net.additionz.network.packet.ChunkLoaderBlockPacket;
import net.additionz.network.packet.TotemPacket;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.fabricmc.loader.api.FabricLoader;
import net.levelz.access.LevelManagerAccess;
import net.levelz.level.LevelManager;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.BinomialDistributionGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.UnaryOperator;

public class AdditionMain implements ModInitializer {

    public static AdditionConfig CONFIG = new AdditionConfig();

    public static final Logger LOGGER = LogManager.getLogger("AdditionZ");

    public static final Map<EntityType<?>, Integer> ENTITY_EXPERIENCE_MAP = new HashMap<>();
    public static final Map<EntityType<?>, Integer> BREEDING_EXPERIENCE_MAP = new HashMap<>();
    public static final Map<Item, Integer> FISHING_EXPERIENCE_MAP = new HashMap<>();
    public static final Map<VillagerProfession, Map<Integer, TradeOfferLoader.LevelTrades>> TRADE_MAP = new HashMap<>();
    public static final Map<Integer, TradeOfferLoader.LevelTrades> WANDERING_TRADER_TRADE_MAP = new HashMap<>();

    public static final TagKey<Block> PATH_BLOCKS = TagKey.create(Registries.BLOCK, identifierOf("path_blocks"));
    public static final TagKey<Block> EAGLE_EYED_ORES = TagKey.create(Registries.BLOCK, identifierOf("eagle_eyed_ores"));
    public static final TagKey<Block> EMPTY_TO_CHESTS = TagKey.create(Registries.BLOCK, identifierOf("empty_to_chests"));
    public static final TagKey<Item> SPYGLASSES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("minecraft", "spyglasses"));

    public static final ResourceLocation BLOCK_PIERCE = identifierOf("block_pierce");
    public static final ResourceKey<Enchantment> BLOCK_PIERCE_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, BLOCK_PIERCE);

    public static final ResourceLocation STAMPEDE = identifierOf("stampede");
    public static final ResourceKey<Enchantment> STAMPEDE_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, STAMPEDE);

    public static final ResourceLocation EAGLE_EYED = identifierOf("eagle_eyed");
    public static final ResourceKey<Enchantment> EAGLE_EYED_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, EAGLE_EYED);

    public static final ResourceLocation INACCURACY_CURSE = identifierOf("inaccuracy_curse");
    public static final ResourceKey<Enchantment> INACCURACY_CURSE_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, INACCURACY_CURSE);

    public static final DataComponentType<ItemStack> CHAINMAIL_LINING = registerComponent("chainmail_lining", builder -> builder.persistent(ItemStack.CODEC).networkSynchronized(ItemStack.STREAM_CODEC));

    public static final Item TOTEM_OF_NON_BREAKING = new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final Item TELEPORT_SCROLL = new TeleportScrollItem(new Item.Properties().stacksTo(16));
    public static final Item TELEPORT_POTION = new TeleportPotion(new Item.Properties().stacksTo(16));

    public static final Block CHUNK_LOADER = new ChunkLoaderBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LODESTONE).noOcclusion().pushReaction(PushReaction.IGNORE));
    public static BlockEntityType<ChunkLoaderEntity> CHUNK_LOADER_ENTITY;
    public static final MenuType<ChunkLoaderScreenHandler> CHUNK_LOADER_SCREEN_HANDLER = new ExtendedScreenHandlerType<>(
            ChunkLoaderScreenHandler::new, ChunkLoaderBlockPacket.PACKET_CODEC);

    public static final List<Direction> DIRECTIONS = Arrays.asList(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH);

    public static final RecipeType<FletchingRecipe> FLETCHING_RECIPE = RecipeType.register("fletching");
    public static final RecipeSerializer<FletchingRecipe> FLETCHING_SERIALIZER = RecipeSerializer.register("fletching", new FletchingRecipe.Serializer());
    public static final RecipeSerializer<ChainmailLiningRecipe> CHAINMAIL_LINING_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, identifierOf("crafting_special_chainmail_lining"),
            new SimpleCraftingRecipeSerializer<>(ChainmailLiningRecipe::new));
    public static MenuType<FletchingScreenHandler> FLETCHING = new MenuType<>(FletchingScreenHandler::new, FeatureFlags.VANILLA_SET);

    public static final Holder<Attribute> GENERIC_RANGE_ATTACK_DAMAGE = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, ResourceLocation.withDefaultNamespace("generic.range_attack_damage"),
            new RangedAttribute("attribute.name.generic.range_attack_damage", 2.0, 0.0, 2048.0));

    public static SoundEvent CHAINMAIL_LINING_HIT_EVENT = Registry.register(BuiltInRegistries.SOUND_EVENT, identifierOf("chainmail_lining_hit"), SoundEvent.createVariableRangeEvent(identifierOf("chainmail_lining_hit")));

    public static final ResourceLocation AGE_INFO = identifierOf("age_info");

    public static final boolean isLevelzLoaded = FabricLoader.getInstance().isModLoaded("levelz");
    public static final boolean isBackSlotLoaded = FabricLoader.getInstance().isModLoaded("backslot");

    public static ResourceLocation identifierOf(String name) {
        return ResourceLocation.fromNamespaceAndPath("additionz", name);
    }

    @Override
    public void onInitialize() {

        // Config
        migrateConfig();
        AutoConfig.register(AdditionConfig.class, JanksonConfigSerializer::new);
        CONFIG = AutoConfig.getConfigHolder(AdditionConfig.class).getConfig();

        // Has to get registered
        Registry.register(BuiltInRegistries.ITEM, identifierOf("totem_of_non_breaking"), TOTEM_OF_NON_BREAKING);
        if (CONFIG.totem_of_non_breaking) {
            LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
                if (key.equals(BuiltInLootTables.END_CITY_TREASURE)) {
                    LootPool pool = LootPool.lootPool().with(LootItem.lootTableItem(TOTEM_OF_NON_BREAKING).build()).setRolls(BinomialDistributionGenerator.binomial(1, 0.8F)).build();
                    tableBuilder.pool(pool);
                }
            });
            ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> entries.accept(TOTEM_OF_NON_BREAKING));
        }
        Registry.register(BuiltInRegistries.ITEM, identifierOf("teleport_scroll"), TELEPORT_SCROLL);
        if (CONFIG.teleport_scroll) {
            net.fabricmc.fabric.api.loot.v3.LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
                if (key.equals(BuiltInLootTables.END_CITY_TREASURE)) {
                    LootPool pool = LootPool.lootPool().with(LootItem.lootTableItem(TELEPORT_SCROLL).build()).setRolls(BinomialDistributionGenerator.binomial(1, 0.2F)).build();
                    tableBuilder.pool(pool);
                }
            });
            TradeOfferHelper.registerWanderingTraderOffers(1, factories -> {
                factories.add(new SimpleTradeFactory(new MerchantOffer(new ItemCost(Items.WRITABLE_BOOK), Optional.of(new ItemCost(Items.EMERALD, 24)), new ItemStack(TELEPORT_SCROLL), 1, 1, 0.0F)));
            });
            ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> entries.accept(TELEPORT_SCROLL));
        }
        Registry.register(BuiltInRegistries.ITEM, identifierOf("teleport_potion"), TELEPORT_POTION);
        if (CONFIG.teleport_potion) {
            TradeOfferHelper.registerWanderingTraderOffers(1, factories -> {
                factories.add(new SimpleTradeFactory(new MerchantOffer(new ItemCost(Items.DRAGON_BREATH), Optional.of(new ItemCost(Items.EMERALD, 42)), new ItemStack(TELEPORT_POTION), 1, 1, 0.0F)));
            });
            ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries -> entries.accept(TELEPORT_POTION));
        }
        Registry.register(BuiltInRegistries.BLOCK, identifierOf("chunk_loader"), CHUNK_LOADER);
        Registry.register(BuiltInRegistries.ITEM, identifierOf("chunk_loader"), new BlockItem(CHUNK_LOADER, new Item.Properties()));
        CHUNK_LOADER_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, identifierOf("chunk_loader_entity"), BlockEntityType.Builder.of(ChunkLoaderEntity::new, CHUNK_LOADER).build(null));
        if (CONFIG.chunk_loader) {
            ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.REDSTONE_BLOCKS).register(entries -> entries.accept(CHUNK_LOADER));
        }
        if (CONFIG.husk_drops_sand) {
            LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
                if ("minecraft:entities/husk".equals(key.location().toString())) {
                    LootPool pool = LootPool.lootPool().with(LootItem.lootTableItem(Items.SAND).build()).setRolls(BinomialDistributionGenerator.binomial(2, 0.9F)).build();
                    tableBuilder.pool(pool);
                }
            });
        }
        if (CONFIG.trident_buried_treasure)
            LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
                if ("minecraft:chests/buried_treasure".equals(key.location().toString())) {
                    LootPool pool = LootPool.lootPool().with(LootItem.lootTableItem(Items.TRIDENT).build()).setRolls(BinomialDistributionGenerator.binomial(1, 0.3F)).build();
                    tableBuilder.pool(pool);
                }
            });

        AdditionServerPacket.init();
        ItemFrameUtil.init();
        LadderUtil.init();

        Registry.register(BuiltInRegistries.MENU, identifierOf("fletching"), FLETCHING);
        Registry.register(BuiltInRegistries.MENU, identifierOf("chunk_loader"), CHUNK_LOADER_SCREEN_HANDLER);

        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new ExperienceLoader());
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new TradeOfferLoader());
    }

    private static void migrateConfig() {
        Path gsonConfigPath = FabricLoader.getInstance().getConfigDir().resolve("additionz.json");
        Path janksonConfigPath = FabricLoader.getInstance().getConfigDir().resolve("additionz.json5");
        if (Files.exists(gsonConfigPath) && !Files.exists(janksonConfigPath)) {
            try {
                Files.copy(gsonConfigPath, janksonConfigPath);
            } catch (IOException e) {
                LOGGER.error("Failed to migrate config {} to {}: {}", gsonConfigPath, janksonConfigPath, e.toString());
            }
        }
    }

    public static boolean tryUseTotemOfNonBreaking(Player playerEntity, ItemStack itemStack) {
        if (AdditionMain.CONFIG.totem_of_non_breaking && !playerEntity.level().isClientSide()) {
            Inventory playerInventory = playerEntity.getInventory();

            for (int i = 0; i < playerInventory.getContainerSize(); i++) {
                if (playerInventory.getItem(i).getItem().equals(AdditionMain.TOTEM_OF_NON_BREAKING)) {
                    if (isLevelzLoaded) {
                        LevelManager levelManager = ((LevelManagerAccess) playerEntity).getLevelManager();
                        if (!levelManager.hasRequiredItemLevel(itemStack.getItem())) {
                            return false;
                        }
                    }

                    playerInventory.getItem(i).shrink(1);
                    itemStack.setDamageValue((int) (itemStack.getMaxDamage() * 0.95F));
                    ServerPlayNetworking.send((ServerPlayer) playerEntity, new TotemPacket());
                    return true;
                }
            }

        }
        return false;
    }

    private static <T> DataComponentType<T> registerComponent(String id, UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, identifierOf(id), builderOperator.apply(DataComponentType.builder()).build());
    }

    private record SimpleTradeFactory(MerchantOffer offer) implements VillagerTrades.ItemListing {

        @Override
        public MerchantOffer getOffer(Entity entity, RandomSource random) {
            return this.offer.copy();
        }
    }

}
