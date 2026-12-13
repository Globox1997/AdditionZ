package net.additionz;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.additionz.block.ChunkLoaderBlock;
import net.additionz.block.entity.ChunkLoaderEntity;
import net.additionz.block.screen.ChunkLoaderScreenHandler;
import net.additionz.config.AdditionConfig;
import net.additionz.data.ConfigResourceCondition;
import net.additionz.data.ExperienceLoader;
import net.additionz.data.TradeOfferLoader;
import net.additionz.item.TeleportPotion;
import net.additionz.item.TeleportScrollItem;
import net.additionz.misc.ChainmailLiningRecipe;
import net.additionz.misc.FletchingRecipe;
import net.additionz.misc.FletchingScreenHandler;
import net.additionz.network.AdditionServerPacket;
import net.additionz.util.FletchingUtil;
import net.additionz.util.ItemFrameUtil;
import net.additionz.util.LadderUtil;
import net.additionz.util.ShovelUtil;
import net.additionz.network.packet.ChunkLoaderBlockPacket;
import net.additionz.network.packet.TotemPacket;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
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
    public static final TagKey<Item> SPYGLASSES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("minecraft", "spyglasses"));

    public static final Identifier BLOCK_PIERCE = identifierOf("block_pierce");
    public static final ResourceKey<Enchantment> BLOCK_PIERCE_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, BLOCK_PIERCE);

    public static final Identifier STAMPEDE = identifierOf("stampede");
    public static final ResourceKey<Enchantment> STAMPEDE_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, STAMPEDE);

    public static final Identifier EAGLE_EYED = identifierOf("eagle_eyed");
    public static final ResourceKey<Enchantment> EAGLE_EYED_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, EAGLE_EYED);

    public static final Identifier INACCURACY_CURSE = identifierOf("inaccuracy_curse");
    public static final ResourceKey<Enchantment> INACCURACY_CURSE_ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT, INACCURACY_CURSE);

    public static final DataComponentType<ItemStack> CHAINMAIL_LINING = registerComponent("chainmail_lining", builder -> builder.persistent(ItemStack.CODEC).networkSynchronized(ItemStack.STREAM_CODEC));

    public static final Item TOTEM_OF_NON_BREAKING = new Item(new Item.Properties().setId(itemKey("totem_of_non_breaking")).stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final Item TELEPORT_SCROLL = new TeleportScrollItem(new Item.Properties().setId(itemKey("teleport_scroll")).stacksTo(16));
    public static final Item TELEPORT_POTION = new TeleportPotion(new Item.Properties().setId(itemKey("teleport_potion")).stacksTo(16).component(DataComponents.CONSUMABLE, Consumables.defaultDrink().consumeSeconds(2.0F).build()).usingConvertsTo(Items.GLASS_BOTTLE));

    public static final Block CHUNK_LOADER = new ChunkLoaderBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.LODESTONE).setId(ResourceKey.create(Registries.BLOCK, identifierOf("chunk_loader"))).noOcclusion().pushReaction(PushReaction.IGNORE_ENTITY));
    public static BlockEntityType<ChunkLoaderEntity> CHUNK_LOADER_ENTITY;
    public static final MenuType<ChunkLoaderScreenHandler> CHUNK_LOADER_SCREEN_HANDLER = new ExtendedMenuType<>(
            ChunkLoaderScreenHandler::new, ChunkLoaderBlockPacket.PACKET_CODEC);

    public static final List<Direction> DIRECTIONS = Arrays.asList(Direction.DOWN, Direction.UP, Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH);

    public static final RecipeType<FletchingRecipe> FLETCHING_RECIPE = RecipeType.register("fletching");
    public static final RecipeSerializer<FletchingRecipe> FLETCHING_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, "fletching", new RecipeSerializer<>(FletchingRecipe.CODEC, FletchingRecipe.STREAM_CODEC));
    public static final RecipeSerializer<ChainmailLiningRecipe> CHAINMAIL_LINING_SERIALIZER = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, identifierOf("crafting_special_chainmail_lining"),
            ChainmailLiningRecipe.SERIALIZER);
    public static MenuType<FletchingScreenHandler> FLETCHING = new MenuType<>(FletchingScreenHandler::new, FeatureFlags.VANILLA_SET);

    public static final Holder<Attribute> GENERIC_RANGE_ATTACK_DAMAGE = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, Identifier.withDefaultNamespace("generic.range_attack_damage"),
            new RangedAttribute("attribute.name.generic.range_attack_damage", 2.0, 0.0, 2048.0));

    public static SoundEvent CHAINMAIL_LINING_HIT_EVENT = Registry.register(BuiltInRegistries.SOUND_EVENT, identifierOf("chainmail_lining_hit"), SoundEvent.createVariableRangeEvent(identifierOf("chainmail_lining_hit")));

    public static final Identifier AGE_INFO = identifierOf("age_info");

    public static final boolean isLevelzLoaded = FabricLoader.getInstance().isModLoaded("levelz");
    public static final boolean isBackSlotLoaded = FabricLoader.getInstance().isModLoaded("backslot");

    public static Identifier identifierOf(String name) {
        return Identifier.fromNamespaceAndPath("additionz", name);
    }

    private static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, identifierOf(name));
    }

    @Override
    public void onInitialize() {

        // Config
        migrateConfig();
        AutoConfig.register(AdditionConfig.class, JanksonConfigSerializer::new);
        CONFIG = AutoConfig.getConfigHolder(AdditionConfig.class).getConfig();

        ResourceConditions.register(ConfigResourceCondition.TYPE);

        // Has to get registered
        Registry.register(BuiltInRegistries.ITEM, identifierOf("totem_of_non_breaking"), TOTEM_OF_NON_BREAKING);
        if (CONFIG.totem_of_non_breaking) {
            LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
                if (key.equals(BuiltInLootTables.END_CITY_TREASURE)) {
                    LootPool pool = LootPool.lootPool().add(LootItem.lootTableItem(TOTEM_OF_NON_BREAKING)).setRolls(ContextIntProviders.binomial(1, 0.8F)).build();
                    tableBuilder.pool(pool);
                }
            });
        }
        Registry.register(BuiltInRegistries.ITEM, identifierOf("teleport_scroll"), TELEPORT_SCROLL);
        if (CONFIG.teleport_scroll) {
            net.fabricmc.fabric.api.loot.v3.LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
                if (key.equals(BuiltInLootTables.END_CITY_TREASURE)) {
                    LootPool pool = LootPool.lootPool().add(LootItem.lootTableItem(TELEPORT_SCROLL)).setRolls(ContextIntProviders.binomial(1, 0.2F)).build();
                    tableBuilder.pool(pool);
                }
            });
        }
        Registry.register(BuiltInRegistries.ITEM, identifierOf("teleport_potion"), TELEPORT_POTION);
        Registry.register(BuiltInRegistries.BLOCK, identifierOf("chunk_loader"), CHUNK_LOADER);
        Registry.register(BuiltInRegistries.ITEM, identifierOf("chunk_loader"), new BlockItem(CHUNK_LOADER, new Item.Properties().setId(itemKey("chunk_loader")).useBlockDescriptionPrefix()));
        CHUNK_LOADER_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, identifierOf("chunk_loader_entity"), FabricBlockEntityTypeBuilder.create(ChunkLoaderEntity::new, CHUNK_LOADER).build());
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, identifierOf("additionz"),
                FabricCreativeModeTab.builder().title(Component.translatable("itemGroup.additionz")).icon(() -> new ItemStack(TOTEM_OF_NON_BREAKING)).displayItems((parameters, output) -> {
                    if (CONFIG.totem_of_non_breaking) {
                        output.accept(TOTEM_OF_NON_BREAKING);
                    }
                    if (CONFIG.teleport_scroll) {
                        output.accept(TELEPORT_SCROLL);
                    }
                    if (CONFIG.teleport_potion) {
                        output.accept(TELEPORT_POTION);
                    }
                    if (CONFIG.chunk_loader) {
                        output.accept(CHUNK_LOADER);
                    }
                }).build());
        if (CONFIG.husk_drops_sand) {
            LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
                if ("minecraft:entities/husk".equals(key.identifier().toString())) {
                    LootPool pool = LootPool.lootPool().add(LootItem.lootTableItem(Items.SAND)).setRolls(ContextIntProviders.binomial(2, 0.9F)).build();
                    tableBuilder.pool(pool);
                }
            });
        }
        if (CONFIG.trident_buried_treasure)
            LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
                if ("minecraft:chests/buried_treasure".equals(key.identifier().toString())) {
                    LootPool pool = LootPool.lootPool().add(LootItem.lootTableItem(Items.TRIDENT)).setRolls(ContextIntProviders.binomial(1, 0.3F)).build();
                    tableBuilder.pool(pool);
                }
            });

        AdditionServerPacket.init();
        ItemFrameUtil.init();
        ShovelUtil.init();
        FletchingUtil.init();
        LadderUtil.init();

        Registry.register(BuiltInRegistries.MENU, identifierOf("fletching"), FLETCHING);
        Registry.register(BuiltInRegistries.MENU, identifierOf("chunk_loader"), CHUNK_LOADER_SCREEN_HANDLER);

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(identifierOf("experience_loader"), new ExperienceLoader());
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(identifierOf("trade_offer_loader"), new TradeOfferLoader());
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

}
